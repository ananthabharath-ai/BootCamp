package com.retry.EventHandling.kafka.producer;

import com.retry.EventHandling.dto.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducerService {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducerService.class);

    @Value("${app.kafka.topics.order-created}")
    private String topic;

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    // We inject the specific "avroKafkaTemplate" bean created in our config class
    public OrderEventProducerService(@Qualifier("avroKafkaTemplate") KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendOrderEvent(OrderCreatedEvent event) {
        log.info("Controller is producing Avro event for orderId: {}", event.getOrderId());
        kafkaTemplate.send(topic, event.getOrderId().toString(), event);
    }
}