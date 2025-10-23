package com.retry.EventHandling.kafka.producer;

import com.retry.EventHandling.kafka.dto.PaymentFailedEvent;
import com.retry.EventHandling.kafka.dto.PaymentProcessedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier; // <-- Import this
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventProducerService {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventProducerService.class);

    @Value("${app.kafka.topics.payment-processed}")
    private String processedTopic;

    @Value("${app.kafka.topics.payment-failed}")
    private String failedTopic;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // --- THIS IS THE ONLY CHANGE NEEDED ---
    // Add the @Qualifier("jsonKafkaTemplate") annotation here.
    public PaymentEventProducerService(@Qualifier("jsonKafkaTemplate") KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendPaymentProcessedEvent(PaymentProcessedEvent event) {
        log.info("Sending PaymentProcessedEvent for orderId: {}", event.getOrderId());
        kafkaTemplate.send(processedTopic, event.getOrderId(), event);
    }

    public void sendPaymentFailedEvent(PaymentFailedEvent event) {
        log.info("Sending PaymentFailedEvent for orderId: {}", event.getOrderId());
        kafkaTemplate.send(failedTopic, event.getOrderId(), event);
    }
}