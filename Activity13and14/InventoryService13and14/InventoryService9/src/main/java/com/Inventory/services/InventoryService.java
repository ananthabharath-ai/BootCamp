package com.Inventory.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// Imports for Serialization
import org.apache.avro.Schema;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.io.JsonEncoder;
import org.apache.avro.specific.SpecificDatumWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Inventory.model.InventoryFailedEvent;
import com.Inventory.model.InventoryReservedEvent;
import com.Inventory.mongodb.model.InventorySaga;
import com.Inventory.mongodb.repositories.InventorySagaRepository;
import com.Inventory.postgres.model.InventoryItem;
import com.Inventory.postgres.model.InventoryOutboxEvent;
import com.Inventory.postgres.repositories.InventoryOutboxEventRepository;
import com.Inventory.postgres.repositories.InventoryRepository;
import com.payment.model.OrderItem;
import com.payment.model.PaymentCompletedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepo;

    @Autowired
    private InventorySagaRepository sagaRepo;

    @Autowired
    private InventoryOutboxEventRepository outboxRepository;

    @Value("${app.kafka.topic.inventory-reserved}")
    private String inventoryReservedTopic;

    @Value("${app.kafka.topic.inventory-reservation-failed}")
    private String inventoryReserveFailedTopic;
    
    // Avro Writers
    private static final SpecificDatumWriter<InventoryReservedEvent> RESERVED_WRITER =
            new SpecificDatumWriter<>(InventoryReservedEvent.getClassSchema());
    private static final Schema RESERVED_SCHEMA = InventoryReservedEvent.getClassSchema();
    
    private static final SpecificDatumWriter<InventoryFailedEvent> FAILED_WRITER =
            new SpecificDatumWriter<>(InventoryFailedEvent.getClassSchema());
    private static final Schema FAILED_SCHEMA = InventoryFailedEvent.getClassSchema();


    @Transactional
    public void processPaymentEvent(PaymentCompletedEvent event) {
        Long orderId = event.getOrderId();
        log.info("Processing inventory for Order ID: {}", orderId);

        // 1. REPLAY ENGINE CHECK
        if (event.getReplayId() != null) {
            log.warn("REPLAY DETECTED for order {}. Replay ID: {}. Skipping inventory reservation.",
                     orderId, event.getReplayId());
            handleReplay(event);
            return; // Exit
        }

        // 2. IDEMPOTENCY CHECK
        InventorySaga existingSaga = sagaRepo.findByOrderId(orderId).orElse(null);
        if (existingSaga != null && 
            ("INVENTORY_RESERVED".equals(existingSaga.getStatus()) || 
             "INVENTORY_RESERVATION_FAILED".equals(existingSaga.getStatus()))) {
            log.warn("DUPLICATE message for already-processed order {}. Skipping.", orderId);
            return; // Exit
        }

        try {
            // 3. INVENTORY RESERVATION LOGIC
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

            // 4. SUCCESS PATH (Outbox)
            log.info("Inventory reserved successfully for order {}", orderId);
            updateSaga(orderId, "INVENTORY_RESERVED", "All items successfully reserved.");
            
            List<com.Inventory.model.InventoryItem> inventoryItems = event.getItems().stream()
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
                    .setItems(inventoryItems)
                    .setAddress(event.getAddress())
                    .setTimestamp(System.currentTimeMillis())
                    .setReplayId(event.getReplayId()) // Copy null replayId
                    .build();

            String payload = serialize(reservedEvent, RESERVED_WRITER, RESERVED_SCHEMA);
            saveToOutbox("INVENTORY_RESERVED", inventoryReservedTopic, orderId, payload);

        } catch (Exception e) {
            // 5. FAILURE PATH (Outbox)
            log.error("Inventory reservation failed for order {}: {}", orderId, e.getMessage());
            updateSaga(orderId, "INVENTORY_RESERVATION_FAILED", e.getMessage());
            
            List<com.Inventory.model.InventoryItem> inventoryItems = event.getItems().stream()
                    .map(item -> com.Inventory.model.InventoryItem.newBuilder()
                            .setProductId(item.getProductId().toString())
                            .setQuantity(item.getQuantity())
                            .build())
                    .collect(Collectors.toList());
            
            InventoryFailedEvent failedEvent = InventoryFailedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setCustomerId(event.getCustomerId())
                    .setCustomerEmail(event.getCustomerEmail())
                    .setItems(inventoryItems)
                    .setReason(e.getMessage())
                    .setTimestamp(System.currentTimeMillis())
                    .setReplayId(event.getReplayId()) // Copy null replayId
                    .build();

            String payload = serialize(failedEvent, FAILED_WRITER, FAILED_SCHEMA);
            saveToOutbox("INVENTORY_RESERVATION_FAILED", inventoryReserveFailedTopic, orderId, payload);
        }
    }

    /**
     * --- 6. UPDATED REPLAY LOGIC ---
     */
    @Transactional
    public void handleReplay(PaymentCompletedEvent event) {
        Long orderId = event.getOrderId();
        InventorySaga originalSaga = sagaRepo.findByOrderId(orderId).orElse(null);

        if (originalSaga == null) {
            log.error("REPLAY ERROR: Cannot find original saga for order {}. Cannot replay.", orderId);
            return;
        }

        log.info("REPLAY: Found original saga for order {}. Status: {}", orderId, originalSaga.getStatus());
        updateSaga(orderId, originalSaga.getStatus(), "Replay of original event");

        List<com.Inventory.model.InventoryItem> inventoryItems = event.getItems().stream()
                .map(item -> com.Inventory.model.InventoryItem.newBuilder()
                        .setProductId(item.getProductId().toString())
                        .setQuantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        // --- THIS IS THE FIX ---
        // If the status is *at or beyond* inventory reservation,
        // it implies inventory *was* successfully reserved.
        if ("INVENTORY_RESERVED".equals(originalSaga.getStatus()) || 
            "ORDER_SHIPPED".equals(originalSaga.getStatus())) { // <-- ADDED THIS CHECK
            
            InventoryReservedEvent reservedEvent = InventoryReservedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setCustomerId(event.getCustomerId())
                    .setCustomerEmail(event.getCustomerEmail())
                    .setOrderDate(event.getOrderDate())
                    .setItems(inventoryItems)
                    .setAddress(event.getAddress())
                    .setTimestamp(System.currentTimeMillis())
                    .setReplayId(event.getReplayId()) // Copy the replayId string
                    .build();
            String payload = serialize(reservedEvent, RESERVED_WRITER, RESERVED_SCHEMA);
            saveToOutbox("INVENTORY_RESERVED", inventoryReservedTopic, orderId, payload);
            log.info("REPLAY: Re-published InventoryReservedEvent for order {}", orderId);

        } else if ("INVENTORY_RESERVATION_FAILED".equals(originalSaga.getStatus())) {
            InventoryFailedEvent failedEvent = InventoryFailedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setCustomerId(event.getCustomerId())
                    .setCustomerEmail(event.getCustomerEmail())
                    .setItems(inventoryItems)
                    .setReason(originalSaga.getReason()) // Use original reason
                    .setTimestamp(System.currentTimeMillis())
                    .setReplayId(event.getReplayId()) // Copy the replayId string
                    .build();
            String payload = serialize(failedEvent, FAILED_WRITER, FAILED_SCHEMA);
            saveToOutbox("INVENTORY_RESERVATION_FAILED", inventoryReserveFailedTopic, orderId, payload);
            log.info("REPLAY: Re-published InventoryFailedEvent for order {}", orderId);
        }
        // --- END OF FIX ---
    }

    // --- 7. REUSABLE SAGA/OUTBOX METHODS ---
    private void updateSaga(Long orderId, String status, String reason) {
    	InventorySaga saga = sagaRepo.findByOrderId(orderId).orElse(new InventorySaga());
        saga.setOrderId(orderId);
        saga.setStatus(status);
        saga.setReason(reason);
        saga.setLastUpdated(Instant.now());
        sagaRepo.save(saga);
    }

    private void saveToOutbox(String eventType, String topic, Long orderId, String payload) {
        if (payload == null) {
            throw new RuntimeException("Failed to serialize Avro event for orderId: " + orderId);
        }
        InventoryOutboxEvent outboxEvent = InventoryOutboxEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType(eventType)
                .topic(topic)
                .eventKey(String.valueOf(orderId))
                .payload(payload)
                .createdAt(Instant.now())
                .build();
        outboxRepository.save(outboxEvent);
    }

    // --- 8. SERIALIZATION HELPER ---
    private <T> String serialize(T event, SpecificDatumWriter<T> writer, Schema schema) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonEncoder encoder = EncoderFactory.get().jsonEncoder(schema, out);
            writer.write(event, encoder);
            encoder.flush();
            out.close();
            return new String(out.toByteArray());
        } catch (IOException e) {
            log.error("Failed to serialize Avro event: {}", e.getMessage(), e);
            return null;
        }
    }
}