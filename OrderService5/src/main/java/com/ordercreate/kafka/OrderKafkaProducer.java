package com.ordercreate.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component; // <-- ADD THIS ANNOTATION

import com.ordercreate.model.OrderCreatedEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class OrderKafkaProducer {

    @Value("${app.kafka.topic.order-created}")
    private String topicName;

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public OrderKafkaProducer(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Sending OrderCreatedEvent to Kafka topic: {}", topicName);
        try {
            // This line will now work because kafkaTemplate is no longer null
            kafkaTemplate.send(topicName, event.getOrderId().toString(), event);
            log.info("Event sent successfully.");
        } catch (Exception e) {
            log.error("Error sending event to Kafka", e);
        }
    }
}