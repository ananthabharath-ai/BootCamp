package com.Inventory.services;

import com.Inventory.kafka.producers.InventoryProducer;
import com.Inventory.model.InventoryFailedEvent;
import com.Inventory.model.InventoryReservedEvent;
import com.Inventory.mongodb.model.InventorySaga;
import com.Inventory.mongodb.repositories.InventorySagaRepository;
import com.Inventory.postgres.model.InventoryItem;
import com.Inventory.postgres.repositories.InventoryRepository;
import com.payment.model.PaymentCompletedEvent;
import com.payment.model.OrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

	@Autowired
    private InventoryRepository inventoryRepo;
	
	@Autowired
    private InventorySagaRepository sagaRepo;
	
	@Autowired
    private InventoryProducer producer;

    @Transactional
    public void processPaymentEvent(PaymentCompletedEvent event) {
        Long orderId = event.getOrderId();
        log.info("Processing inventory for Order ID: {}", orderId);

        try {
            // Perform the check and reserve logic in a single, atomic loop.
            for (OrderItem item : event.getItems()) {
                String productId = item.getProductId().toString();
                int quantityToReserve = item.getQuantity();

                log.info("Reserving inventory for productId: {}, quantity: {}", productId, quantityToReserve);

                InventoryItem inv = inventoryRepo.findById(productId)
                        .orElseThrow(() -> new RuntimeException("Inventory not found for product: " + productId));

                if (inv.getQuantity() < quantityToReserve) {
                    throw new RuntimeException("Insufficient stock for product: " + productId +
                            ". Requested: " + quantityToReserve + ", Available: " + inv.getQuantity());
                }

                inv.setQuantity(inv.getQuantity() - quantityToReserve);
                inventoryRepo.save(inv);
            }

            // success path
            log.info("Inventory reserved successfully for order {}", orderId);
            updateSaga(orderId, "INVENTORY_RESERVED", "All items successfully reserved.");
            List<com.Inventory.model.InventoryItem> paymentItems = event.getItems().stream()
                    .map(item -> com.Inventory.model.InventoryItem.newBuilder()
                            .setProductId(item.getProductId().toString())
                            .setQuantity(item.getQuantity())
                            .build())
                    .collect(Collectors.toList());
            InventoryReservedEvent reservedEvent = InventoryReservedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setCustomerId(event.getCustomerId())
                    .setCustomerEmail(event.getCustomerEmail())
                    .setOrderDate(event.getOrderDate())
                    .setItems(paymentItems)
                    .setAddress(event.getAddress())
                    .setTimestamp(System.currentTimeMillis())
                    .build();

            producer.sendInventoryReserved(reservedEvent);

        } catch (Exception e) {
            // failure path
            // If any exception occurs, @Transactional rolls back all database changes.
            log.error("Inventory reservation failed for order {}: {}", orderId, e.getMessage());
            updateSaga(orderId, "INVENTORY_RESERVATION_FAILED", e.getMessage());
            List<com.Inventory.model.InventoryItem> paymentItems = event.getItems().stream()
                    .map(item -> com.Inventory.model.InventoryItem.newBuilder()
                            .setProductId(item.getProductId().toString())
                            .setQuantity(item.getQuantity())
                            .build())
                    .collect(Collectors.toList());
            InventoryFailedEvent failedEvent = InventoryFailedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setCustomerId(event.getCustomerId())
                    .setCustomerEmail(event.getCustomerEmail())
                    .setItems(paymentItems)
                    .setReason(e.getMessage())
                    .setTimestamp(System.currentTimeMillis())
                    .build();

            producer.sendInventoryReservedFailed(failedEvent);
            
            // Log the error but don't re-throw, as the failure has been handled by sending an event.
        }
    }

    private void updateSaga(Long orderId, String status, String reason) {
    	InventorySaga saga = sagaRepo.findByOrderId(orderId).orElse(new InventorySaga());
        saga.setOrderId(orderId);
        saga.setStatus(status);
        saga.setReason(reason);
        saga.setLastUpdated(Instant.now());
        sagaRepo.save(saga);
    }
}