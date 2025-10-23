package com.retry.EventHandling.service.payment;

import com.retry.EventHandling.dto.OrderCreatedEvent;
import com.retry.EventHandling.kafka.dto.PaymentFailedEvent;
import com.retry.EventHandling.kafka.dto.PaymentProcessedEvent;
import com.retry.EventHandling.kafka.producer.PaymentEventProducerService;
import com.retry.EventHandling.persistence.postgres.model.PaymentTransaction;
import com.retry.EventHandling.persistence.postgres.repository.PaymentTransactionRepository;
import com.retry.EventHandling.service.log.PaymentLoggingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.RetryContext;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);
    private final PaymentTransactionRepository postgresRepository;
    private final PaymentLoggingService mongoLogger;
    private final PaymentEventProducerService kafkaProducer;
    private final Random random = new Random();

    public PaymentProcessingService(PaymentTransactionRepository postgresRepository,
                                  PaymentLoggingService mongoLogger,
                                  PaymentEventProducerService kafkaProducer) {
        this.postgresRepository = postgresRepository;
        this.mongoLogger = mongoLogger;
        this.kafkaProducer = kafkaProducer;
    }

    private int getAttemptCount() {
        RetryContext context = RetrySynchronizationManager.getContext();
        return context != null ? context.getRetryCount() + 1 : 1;
    }

    @Retryable(
            value = { IllegalStateException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public void processPayment(OrderCreatedEvent event) throws IllegalStateException {
        int attempt = getAttemptCount();
        log.info("Processing payment for orderId: {} (Attempt: {})", event.getOrderId(), attempt);

        if (random.nextBoolean()) {
            String errorMessage = "Payment gateway timed out";
            log.warn("Payment failed for orderId: {} on attempt {}. Reason: {}", event.getOrderId(), attempt, errorMessage);
            mongoLogger.logEvent(event.getOrderId().toString(), "FAILURE_ATTEMPT", errorMessage, attempt);
            throw new IllegalStateException(errorMessage);
        }

        log.info("Payment successful for orderId: {} on attempt {}", event.getOrderId(), attempt);
        String gatewayPaymentId = UUID.randomUUID().toString();

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setGatewayPaymentId(gatewayPaymentId);
        transaction.setOrderId(event.getOrderId().toString());
        transaction.setAmount(event.getTotalAmount());
        transaction.setStatus("SUCCESS");
        transaction.setTransactionDate(LocalDateTime.now());
        postgresRepository.save(transaction);
        log.info("Saved successful transaction to PostgreSQL for orderId: {}", event.getOrderId());

        mongoLogger.logEvent(event.getOrderId().toString(), "SUCCESS", "Payment processed successfully", attempt);

        PaymentProcessedEvent processedEvent = new PaymentProcessedEvent(
                event.getOrderId().toString(),
                gatewayPaymentId,
                event.getTotalAmount(),
                "SUCCESS"
        );
        kafkaProducer.sendPaymentProcessedEvent(processedEvent);
    }

    @Recover
    public void recover(IllegalStateException e, OrderCreatedEvent event) {
        log.error("FINAL FAILURE for orderId: {}. All retry attempts exhausted.", event.getOrderId(), e);

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setGatewayPaymentId(null);
        transaction.setOrderId(event.getOrderId().toString());
        transaction.setAmount(event.getTotalAmount());
        transaction.setStatus("FAILURE");
        transaction.setTransactionDate(LocalDateTime.now());
        postgresRepository.save(transaction);
        log.info("Saved final failed transaction to PostgreSQL for orderId: {}", event.getOrderId());

        String finalReason = "Exhausted all 3 retry attempts. Last error: " + e.getMessage();
        mongoLogger.logEvent(event.getOrderId().toString(), "FAILURE_FINAL", finalReason, 3);

        PaymentFailedEvent failedEvent = new PaymentFailedEvent(
                event.getOrderId().toString(),
                finalReason,
                "FAILURE"
        );
        kafkaProducer.sendPaymentFailedEvent(failedEvent);
    }
}