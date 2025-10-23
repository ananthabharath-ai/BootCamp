package com.Inventory.kafka.consumers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.Inventory.services.InventoryService;
import com.payment.model.PaymentCompletedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryConsumer {

    @Autowired
    private InventoryService inventoryService;

    @KafkaListener(
        topics = "${app.kafka.topic.payment-processed}", 
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(PaymentCompletedEvent payment) {
        log.info("Received PaymentCompletedEvent for order {}", payment.getOrderId());
        try {
            inventoryService.processPaymentEvent(payment);
        } catch (Exception e) {
            log.error("Inventory Allocation Error for order id {}", payment.getOrderId(), e.getMessage());
        }
    }
}