package com.payment.services;

import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import com.order.model.OrderCreatedEvent;
import com.payment.kafka.producers.PaymentProducer;
import com.payment.model.PaymentCompletedEvent;
import com.payment.model.PaymentFailedEvent;
import com.payment.mongodb.model.PaymentRetryLog;
import com.payment.mongodb.model.PaymentSaga;
import com.payment.mongodb.repositories.PaymentRetryRepository;
import com.payment.mongodb.repositories.PaymentSagaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

	@Autowired
    private PaymentProducer producer;
	
	@Autowired
    private PaymentRetryRepository retryRepository;
   
	@Autowired
	private PaymentSagaRepository sagaRepository;

    private static final int MAX_RETRIES = 3;
    private final Random random = new Random();

    @Retryable(
        value = Exception.class,
        maxAttemptsExpression = "#{T(Integer).valueOf(3)}",
        backoff = @Backoff(delay = 2000)
    )
    public void processPayment(OrderCreatedEvent order) throws Exception {

        // Load or initialize retry log
        PaymentRetryLog retryLog = retryRepository.findByOrderId(order.getOrderId())
                .orElse(PaymentRetryLog.builder()
                        .orderId(order.getOrderId())
                        .customerId(order.getCustomerId().toString())
                        .attempt(0)
                        .status("Pending")
                        .lastUpdated(Instant.now())
                        .build());

        // Use AtomicInteger to maintain state safely
        AtomicInteger attemptCounter = new AtomicInteger(retryLog.getAttempt());
        int attempt = attemptCounter.incrementAndGet();

        retryLog.setAttempt(attempt);
        retryLog.setStatus("Pending");
        retryLog.setLastUpdated(Instant.now());
        retryRepository.save(retryLog);

        log.info("Attempt {} for order {}", attempt, order.getOrderId());

        // Simulate payment processing
        Thread.sleep(1000);
        boolean success = random.nextBoolean();

        if (success) {
            // Map OrderItems from OrderCreatedEvent to PaymentCompletedEvent
            List<com.payment.model.OrderItem> paymentItems = order.getItems().stream()
                    .map(item -> com.payment.model.OrderItem.newBuilder()
                            .setProductId(item.getProductId().toString())
                            .setQuantity(item.getQuantity())
                            .setPrice(item.getPrice())
                            .build())
                    .collect(Collectors.toList());

            PaymentCompletedEvent completed = PaymentCompletedEvent.newBuilder()
                    .setOrderId(order.getOrderId())
                    .setPaymentId("PAY-" + order.getOrderId() + "-" + System.currentTimeMillis())
                    .setCustomerId(order.getCustomerId().toString())
                    .setCustomerEmail(order.getEmail().toString())
                    .setOrderDate(order.getOrderDate().toString())
                    .setAmount(order.getTotalAmount())
                    .setItems(paymentItems)
                    .setAddress(order.getAddress().toString())
                    .setTimestamp(Instant.now().toEpochMilli())
                    .build();

            producer.sendPaymentCompleted(completed);

            sagaRepository.save(PaymentSaga.builder()
                    .orderId(order.getOrderId())
                    .customerId(order.getCustomerId().toString())
                    .status("Processed")
                    .attempts(attempt)
                    .lastUpdated(Instant.now())
                    .build());

            // mark retry log as completed
            retryLog.setStatus("Completed");
            retryLog.setLastUpdated(Instant.now());
            retryRepository.save(retryLog);

            log.info(" Payment processed successfully for order {}", order.getOrderId());
        } else {
            if (attempt >= MAX_RETRIES) {
                PaymentFailedEvent failed = PaymentFailedEvent.newBuilder()
                        .setOrderId(order.getOrderId())
                        .setCustomerId(order.getCustomerId().toString())
                        .setCustomerEmail(order.getEmail().toString())
                        .setAmount(order.getTotalAmount())
                        .setReason("Payment failed after retries")
                        .setTimestamp(Instant.now().toEpochMilli())
                        .build();

                producer.sendPaymentFailed(failed);

                // Finalize saga
                sagaRepository.save(PaymentSaga.builder()
                        .orderId(order.getOrderId())
                        .customerId(order.getCustomerId().toString())
                        .status("Failed")
                        .attempts(attempt)
                        .lastUpdated(Instant.now())
                        .build());

                // mark retry log as failed
                retryLog.setStatus("Failed");
                retryLog.setLastUpdated(Instant.now());
                retryRepository.save(retryLog);

                log.error(" Payment failed for order {} after {} attempts", order.getOrderId(), attempt);
            } else {
                log.warn("Payment attempt {} failed for order {}, retrying...", attempt, order.getOrderId());
                throw new Exception("Payment attempt failed, triggering retry");
            }
        }
    }
}