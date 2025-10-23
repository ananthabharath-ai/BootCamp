package com.payment.services;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.payment.kafka.producers.PaymentEventProducer;
import com.payment.model.OrderCreatedEvent;
import com.payment.model.PaymentFailedEvent;
import com.payment.model.PaymentProcessedEvent;
import com.payment.mongodb.model.PaymentAttempt;
import com.payment.mongodb.repositories.PaymentAttemptRepository;
import com.payment.postgres.model.PaymentTransaction;
import com.payment.postgres.repositories.PaymentTransactionRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentService {

    @Autowired
    private PaymentTransactionRepository transactionRepository;

    @Autowired
    private PaymentAttemptRepository attemptRepository;

    @Autowired
    private PaymentEventProducer eventProducer;

    private final Random random = new Random();
    private final AtomicInteger attemptCounter = new AtomicInteger(0);

    @Retryable(
            value = { Exception.class },
            exclude = { IllegalArgumentException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    @Transactional
    public void processPayment(OrderCreatedEvent event) throws Exception {
        log.info("Validating incoming OrderCreatedEvent");
        if (event == null) {
            throw new IllegalArgumentException("OrderCreatedEvent cannot be null.");
        }
        if (!StringUtils.hasText(event.getOrderId())) {
            throw new IllegalArgumentException("Order ID is required.");
        }
        if (!StringUtils.hasText(event.getCustomerId())) {
            throw new IllegalArgumentException("Customer ID is required.");
        }
        if (!StringUtils.hasText(event.getOrderDate())) {
            throw new IllegalArgumentException("Order Date is required.");
        }
        if (!StringUtils.hasText(event.getAddress())) {
            throw new IllegalArgumentException("Address is required.");
        }
        if (event.getTotalAmount() <= 0) {
            throw new IllegalArgumentException("Total Amount must be a positive number.");
        }

        if (event.getStatus() == null || !"CREATED".equalsIgnoreCase(event.getStatus().toString())) {
            log.warn("Received order with unexpected or missing status: '{}'. Order will not be processed.", event.getStatus());
            throw new IllegalArgumentException("Payment can only be processed for orders with a 'CREATED' status.");
        }
        log.info("Validation successful for orderId: {}", event.getOrderId());


        int currentAttempt = attemptCounter.incrementAndGet();
        String orderId = event.getOrderId().toString();
        log.info("Attempting to process payment for orderId: {}. Attempt: {}", orderId, currentAttempt);

        logAttempt(orderId, currentAttempt, "ATTEMPTING", null);
        
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (random.nextInt(10) < 6) {
            log.warn("Payment simulation FAILED for orderId: {}", orderId);
            logAttempt(orderId, currentAttempt, "FAILURE", "Payment gateway declined");
            throw new Exception("Payment Gateway Simulation Failed");
        }

        log.info("Payment simulation SUCCEEDED for orderId: {}", orderId);

        updateFinalTransactionStatus(orderId, "PROCESSED");

        logAttempt(orderId, currentAttempt, "SUCCESS", "Payment processed successfully");

        PaymentProcessedEvent successEvent = PaymentProcessedEvent.newBuilder()
                .setOrderId(orderId)
                .setPaymentId(UUID.randomUUID().toString())
                .setAmount(event.getTotalAmount())
                .setTimestamp(Instant.now().toEpochMilli())
                .build();
        eventProducer.sendPaymentProcessedEvent(successEvent);
        
        attemptCounter.set(0);
    }

    @Recover
    public void recoverFromValidationFailure(IllegalArgumentException e, OrderCreatedEvent event) {
        log.warn("Validation failed for order data. No retries will be performed. Reason: {}", e.getMessage());
        throw e;
    }

    @Recover
    public void recoverFromPaymentFailure(Exception e, OrderCreatedEvent event) {
        // A null-check is needed here because the event could be null if the initial validation failed
        String orderId = (event != null && event.getOrderId() != null) ? event.getOrderId().toString() : "UNKNOWN";
        log.error("All payment retries failed for orderId: {}. Finalizing as FAILED.", orderId, e);

        // Only proceed if we have a valid orderId
        if (!"UNKNOWN".equals(orderId)) {
            updateFinalTransactionStatus(orderId, "FAILED");

            PaymentFailedEvent failedEvent = PaymentFailedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setAmount(event.getTotalAmount())
                    .setReason("Payment failed after multiple retries.")
                    .setTimestamp(Instant.now().toEpochMilli())
                    .build();
            eventProducer.sendPaymentFailedEvent(failedEvent);
        }

        attemptCounter.set(0);
    }

    private void logAttempt(String orderId, int attemptNumber, String status, String reason) {
        PaymentAttempt attempt = new PaymentAttempt();
        attempt.setOrderId(orderId);
        attempt.setAttemptNumber(attemptNumber);
        attempt.setStatus(status);
        attempt.setReason(reason);
        attempt.setTimeStamp(Instant.now());
        attemptRepository.save(attempt);
    }

    private void updateFinalTransactionStatus(String orderId, String status) {
        PaymentTransaction transaction = transactionRepository.findByOrderId(orderId)
                .orElse(new PaymentTransaction());

        transaction.setOrderId(orderId);
        transaction.setStatus(status);
        transaction.setLastUpdated(Instant.now());
        transactionRepository.save(transaction);
    }
}