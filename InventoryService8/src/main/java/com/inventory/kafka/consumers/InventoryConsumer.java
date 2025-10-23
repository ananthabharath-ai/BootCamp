package com.inventory.kafka.consumers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.inventory.model.PaymentProcessedEvent;
import com.inventory.services.InventoryService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryConsumer {

	@Autowired
    private  InventoryService inventoryService;

    @KafkaListener(topics = "${app.kafka.topic.order-created}", groupId = "inventory-service-group")
    public void consumePaymentProcessedEvent(PaymentProcessedEvent event) {
        // Delegate all logic to the service
        inventoryService.processPaymentEvent(
            event.getOrderId().toString(),
            event.getPaymentId().toString(),
            event.getAmount(),
            event.getItems()
        );
    }
}