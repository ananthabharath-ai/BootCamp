package com.all.orderservice.listener;

import com.all.orderservice.dto.OrderCreatedEvent;
import com.all.orderservice.service.OrderEventService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private final OrderEventService service;

    public OrderEventListener(OrderEventService service) {
        this.service = service;
    }

    @KafkaListener(topics = "${app.kafka.topic.order-created}", groupId = "order-events-group")
    public void consume(ConsumerRecord<String, OrderCreatedEvent> record) {
        OrderCreatedEvent event = record.value();
        System.out.println("Consumed from Kafka: " + event);
        service.saveEvent(event); // Save to MongoDB
    }
}