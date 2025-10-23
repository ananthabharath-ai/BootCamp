package com.payment.services;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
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

        // --- 1. REPLAY ENGINE CHECK ---
        if (order.getReplayId() != null) {
            log.warn("REPLAY DETECTED for order {}. Replay ID: {}. Skipping payment.", 
                     order.getOrderId(), order.getReplayId());
            handleReplay(order); // Pass the incoming event to handleReplay
            return; // Exit
        }

        // --- 2. IDEMPOTENCY CHECK ---
        Optional<PaymentSaga> existingSaga = sagaRepository.findByOrderId(order.getOrderId());
        if (existingSaga.isPresent()) {
            String status = existingSaga.get().getStatus();
            if ("Processed".equals(status) || "Failed".equals(status)) {
                log.warn("DUPLICATE message for already-processed order {}. Skipping.", order.getOrderId());
                // Optional: Re-publish original event if needed for downstream
                // handleReplay(order); // Or similar logic
                return; // Exit
            }
        }

        // --- 3. Retry Log Logic ---
        PaymentRetryLog retryLog = retryRepository.findByOrderId(order.getOrderId())
                .orElse(PaymentRetryLog.builder()
                        .orderId(order.getOrderId())
                        .customerId(order.getCustomerId().toString())
                        .attempt(0)
                        .status("Pending")
                        .lastUpdated(Instant.now())
                        .build());
        
        AtomicInteger attemptCounter = new AtomicInteger(retryLog.getAttempt());
        int attempt = attemptCounter.incrementAndGet();
        retryLog.setAttempt(attempt);
        retryLog.setStatus("Pending");
        retryLog.setLastUpdated(Instant.now());
        retryRepository.save(retryLog);

        log.info("Attempt {} for order {}", attempt, order.getOrderId());

        Thread.sleep(1000); // Simulate work
        boolean success = random.nextBoolean();

        if (success) {
            // Build PaymentCompletedEvent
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
                    // --- COPY REPLAY ID (will be null here) ---
                    .setReplayId(order.getReplayId()) 
                    .build();

            // Send event
            producer.sendPaymentCompleted(completed); 
            
            // Save saga state
            sagaRepository.save(PaymentSaga.builder()
                    .orderId(order.getOrderId()) 
                    .customerId(order.getCustomerId().toString())
                    .status("Processed")
                    .attempts(attempt)
                    .lastUpdated(Instant.now())
                    .build()); 

            // Update retry log
            retryLog.setStatus("Completed");
            retryRepository.save(retryLog); 

            log.info(" Payment processed successfully for order {}", order.getOrderId());
            
        } else { // Payment failed
            if (attempt >= MAX_RETRIES) {
                // Build PaymentFailedEvent
                PaymentFailedEvent failed = PaymentFailedEvent.newBuilder()
                        .setOrderId(order.getOrderId())
                        .setCustomerId(order.getCustomerId().toString())
                        .setCustomerEmail(order.getEmail().toString())
                        .setAmount(order.getTotalAmount())
                        .setReason("Payment failed after " + attempt + " attempts")
                        .setTimestamp(Instant.now().toEpochMilli())
                        // --- COPY REPLAY ID (will be null here) ---
                        .setReplayId(order.getReplayId()) 
                        .build();

                // Send event
                producer.sendPaymentFailed(failed);

                // Save saga state
                sagaRepository.save(PaymentSaga.builder()
                        .orderId(order.getOrderId()) 
                        .customerId(order.getCustomerId().toString())
                        .status("Failed")
                        .attempts(attempt)
                        .lastUpdated(Instant.now())
                        .build()); 

                // Update retry log
                retryLog.setStatus("Failed");
                retryRepository.save(retryLog); 

                log.error(" Payment failed for order {} after {} attempts", order.getOrderId(), attempt);
            } else {
                // Throw exception to trigger Spring @Retryable
                log.warn("Payment attempt {} failed for order {}, retrying...", attempt, order.getOrderId());
                throw new Exception("Payment attempt failed, triggering retry");
            }
        }
    }
    
    /**
     * Handles replayed OrderCreatedEvent.
     * Finds the original result and re-publishes the corresponding payment event.
     */
    public void handleReplay(OrderCreatedEvent order) { // Accept the incoming event
        PaymentSaga originalSaga = sagaRepository.findByOrderId(order.getOrderId())
                .orElse(null);

        if (originalSaga == null) {
            log.error("REPLAY ERROR: Cannot find original saga for order {}. Cannot replay.", order.getOrderId());
            // Optionally publish a specific 'ReplayFailedEvent' or just log
            return;
        }

        if ("Processed".equals(originalSaga.getStatus())) {
            // Re-build a 'lite' successful event from the incoming order data
             List<com.payment.model.OrderItem> paymentItems = order.getItems().stream()
                    .map(item -> com.payment.model.OrderItem.newBuilder()
                            .setProductId(item.getProductId().toString())
                            .setQuantity(item.getQuantity())
                            .setPrice(item.getPrice())
                            .build())
                    .collect(Collectors.toList());
                    
            PaymentCompletedEvent completed = PaymentCompletedEvent.newBuilder()
                    .setOrderId(order.getOrderId())
                    .setPaymentId("REPLAY-PAY-" + order.getOrderId()) // Indicate it's a replay
                    .setCustomerId(order.getCustomerId().toString())
                    .setCustomerEmail(order.getEmail().toString())
                    .setOrderDate(order.getOrderDate().toString())
                    .setAmount(order.getTotalAmount())
                    .setItems(paymentItems)
                    .setAddress(order.getAddress().toString())
                    .setTimestamp(Instant.now().toEpochMilli())
                     // --- COPY REPLAY ID (will be a STRING here) ---
                    .setReplayId(order.getReplayId()) 
                    .build();
            
            producer.sendPaymentCompleted(completed);
            log.info("REPLAY: Re-published PaymentCompletedEvent for order {}", order.getOrderId());

        } else if ("Failed".equals(originalSaga.getStatus())) {
            // Re-build the failure event
            PaymentFailedEvent failed = PaymentFailedEvent.newBuilder()
                        .setOrderId(order.getOrderId())
                        .setCustomerId(order.getCustomerId().toString())
                        .setCustomerEmail(order.getEmail().toString())
                        .setAmount(order.getTotalAmount())
                        .setReason("Replay of original payment failure (attempts: " + originalSaga.getAttempts() + ")")
                        .setTimestamp(Instant.now().toEpochMilli())
                        // --- COPY REPLAY ID (will be a STRING here) ---
                        .setReplayId(order.getReplayId()) 
                        .build();
            
            producer.sendPaymentFailed(failed);
            log.info("REPLAY: Re-published PaymentFailedEvent for order {}", order.getOrderId());
        } else {
             log.warn("REPLAY: Original saga for order {} has unexpected status '{}'. Not re-publishing.", 
                      order.getOrderId(), originalSaga.getStatus());
        }
    }
}