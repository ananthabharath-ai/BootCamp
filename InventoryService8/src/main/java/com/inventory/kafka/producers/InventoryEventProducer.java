package com.inventory.kafka.producers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.inventory.model.InventoryReserveRequestedEvent;
import com.inventory.model.OrderCancelledEvent;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class InventoryEventProducer {

	@Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.inventory-reserve-requested}")
    private String reserveTopic;

    @Value("${app.kafka.topic.order-cancelled}")
    private String cancelTopic;

    public void sendInventoryReserveEvent(InventoryReserveRequestedEvent event) {
        try {
			 log.info("Sending InventoryReserveEvent for orderId: {}", event.getOrderId());
			 kafkaTemplate.send(reserveTopic,event.getOrderId().toString(),event);
		}catch (Exception e) {
			 log.error("Failed to send InventoryReserveEvent for orderId: {}", event.getOrderId(), e.getMessage());
		}
    }

    public void sendOrderCancelledEvent(OrderCancelledEvent event) {
    	 try {
			 log.info("Sending OrderCancelledEvent for orderId: {}", event.getOrderId());
			 kafkaTemplate.send(cancelTopic,event.getOrderId().toString(),event);
		}catch (Exception e) {
			 log.error("Failed to send OrderCancelledEvent for orderId: {}", event.getOrderId(), e.getMessage());
		}
    }
}