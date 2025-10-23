package com.retry.EventHandling.kafka.consumer;

import com.retry.EventHandling.dto.OrderCreatedEvent;
import com.retry.EventHandling.service.payment.PaymentProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderConsumerService {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumerService.class);
    private final PaymentProcessingService paymentProcessingService;

    public OrderConsumerService(PaymentProcessingService paymentProcessingService) {
        this.paymentProcessingService = paymentProcessingService;
    }

    @KafkaListener(topics = "${app.kafka.topics.order-created}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for orderId: {}", event.getOrderId());
        try {
            paymentProcessingService.processPayment(event);
        } catch (Exception e) {
            // This will catch the exception after the @Recover method has already handled the final failure.
            log.error("FATAL: Could not process payment for order {} after all retries.", event.getOrderId(), e);
        }
    }
}