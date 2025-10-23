package com.Inventory.kafka.producers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.Inventory.model.InventoryFailedEvent;
import com.Inventory.model.InventoryReservedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryProducer {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topic.inventory-reserved}")
    private String inventoryReserved;

    @Value("${app.kafka.topic.inventory-reservation-failed}")
    private String inventoryReserveFailed;

    public void sendInventoryReserved(InventoryReservedEvent event) {
        kafkaTemplate.send(inventoryReserved, String.valueOf(event.getOrderId()), event);
        log.info("Sent InventoryReservedEvent for order {}", event.getOrderId());
    }

    public void sendInventoryReservedFailed(InventoryFailedEvent event) {
        kafkaTemplate.send(inventoryReserveFailed, String.valueOf(event.getOrderId()), event);
        log.info("Sent InventoryFailedEvent for order {}", event.getOrderId());
    }
}