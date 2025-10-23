package com.Shipping.servcies;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

import org.apache.avro.Schema;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.io.JsonEncoder;
import org.apache.avro.specific.SpecificDatumWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Inventory.model.InventoryReservedEvent;
import com.Shipping.model.ShipmentCreatedEvent;
import com.Shipping.mongo.model.SagaState;
import com.Shipping.mongo.repositories.SagaStateRepository;
import com.Shipping.postgres.model.Shipment;
import com.Shipping.postgres.model.ShippingOutboxEvent;
import com.Shipping.postgres.repositories.ShipmentRepository;
import com.Shipping.postgres.repositories.ShippingOutboxEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ShippingService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private SagaStateRepository sagaStateRepository;
    
    @Autowired
    private ShippingOutboxEventRepository outboxRepository;

    @Value("${app.kafka.topic.shipping-scheduled}")
    private String shippingScheduledTopic;

    private static final SpecificDatumWriter<ShipmentCreatedEvent> WRITER =
            new SpecificDatumWriter<>(ShipmentCreatedEvent.getClassSchema());
    private static final Schema SCHEMA = ShipmentCreatedEvent.getClassSchema();
    
    private final Random random = new Random();

    @Transactional
    public void scheduleShipment(InventoryReservedEvent event) {
        Long orderId = event.getOrderId();
        log.info("Processing shipment for orderId: {}", orderId);

        // 1. REPLAY ENGINE CHECK
        if (event.getReplayId() != null) {
            log.warn("REPLAY DETECTED for order {}. Replay ID: {}. Skipping shipment creation.",
                     orderId, event.getReplayId());
            handleReplay(event);
            return; // Exit
        }

        // 2. IDEMPOTENCY CHECK
        SagaState existingSaga = sagaStateRepository.findByOrderId(orderId).orElse(null);
        if (existingSaga != null && 
            ("ORDER_SHIPPED".equals(existingSaga.getStatus()) || 
             "SHIPMENT_FAILED".equals(existingSaga.getStatus()))) {
            log.warn("DUPLICATE message for already-processed order {}. Skipping.", orderId);
            return; // Exit
        }

        try {
            // 1. Update saga state
            updateSagaState(orderId, "SCHEDULING_SHIPMENT", null, null, null);

            // 2. Simulate booking a carrier
            String carrier = random.nextBoolean() ? "BlueDart" : "Delhivery";
            String trackingNumber = carrier.substring(0, 2).toUpperCase() + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
            LocalDate estimatedDelivery = LocalDate.now().plusDays(random.nextInt(3) + 3);

            // 3. Create and save the shipment record
            Shipment shipment = Shipment.builder()
                    .orderId(orderId)
                    .shipmentId("SHP-" + orderId + "-" + System.currentTimeMillis())
                    .customerId(event.getCustomerId().toString())
                    .carrier(carrier)
                    .trackingNumber(trackingNumber)
                    .shipmentDate(Instant.now())
                    .estimatedDeliveryDate(estimatedDelivery)
                    .build();
            shipmentRepository.save(shipment);
            
            log.info("Shipment created for orderId: {} with tracking number: {}", orderId, trackingNumber);

            // 4. Update the saga state
            updateSagaState(orderId, "ORDER_SHIPPED", carrier, trackingNumber, null);

            // 5. Build the event
            ShipmentCreatedEvent scheduledEvent = ShipmentCreatedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setShipmentId(shipment.getShipmentId())
                    .setCustomerId(event.getCustomerId())
                    .setCustomerEmail(event.getCustomerEmail())
                    .setCarrier(carrier)
                    .setTrackingNumber(trackingNumber)
                    .setShipmentDate(shipment.getShipmentDate())
                    .setEstimatedDeliveryDate(estimatedDelivery.toString())
                    .setTimestamp(Instant.now())
                    .setReplayId(event.getReplayId()) // Copy null replayId
                    .build();

            // 6. SAVE TO OUTBOX
            String payload = serialize(scheduledEvent);
            saveToOutbox(shippingScheduledTopic, orderId, payload);

        } catch (Exception e) {
            log.error("Failed to schedule shipment for orderId: {}. Reason: {}", orderId, e.getMessage(), e); // Added 'e' to log
            updateSagaState(orderId, "SHIPMENT_FAILED", null, null, e.getMessage());
        }
    }

    /**
     * --- 7. UPDATED METHOD: REPLAY LOGIC (WITH NULL-CHECKS) ---
     */
    @Transactional
    public void handleReplay(InventoryReservedEvent event) {
        Long orderId = event.getOrderId();
        
        Shipment originalShipment = shipmentRepository.findByOrderId(orderId).orElse(null);

        if (originalShipment == null) {
            // This is the most likely case if the original shipment failed.
            // We can't re-publish a ShipmentCreatedEvent, but we also don't want to block the replay.
            log.warn("REPLAY: Cannot find original shipment for order {}. This is normal if shipment failed. Skipping.", orderId);
            
            // We MUST update the saga state so the replay can continue (if needed)
            updateSagaState(orderId, "SHIPMENT_FAILED", null, null, "Replay of original shipment failure.");
            return;
        }

        // --- NULL-SAFE CHECKS FOR ALL FIELDS ---
        // If the original shipment exists, build the event safely.
        
        String shipmentId = (originalShipment.getShipmentId() != null) 
                            ? originalShipment.getShipmentId() : "SHP-UNKNOWN-REPLAY";
                            
        String customerId = (originalShipment.getCustomerId() != null) 
                            ? originalShipment.getCustomerId() : event.getCustomerId().toString(); // Fallback to incoming event
                            
        String carrier = (originalShipment.getCarrier() != null) 
                            ? originalShipment.getCarrier() : "UNKNOWN";
                            
        String trackingNumber = (originalShipment.getTrackingNumber() != null) 
                            ? originalShipment.getTrackingNumber() : "UNKNOWN";
                            
        String estimatedDelivery = (originalShipment.getEstimatedDeliveryDate() != null) 
                            ? originalShipment.getEstimatedDeliveryDate().toString() : "N/A";
                            
        Instant shipmentDate = (originalShipment.getShipmentDate() != null) 
                            ? originalShipment.getShipmentDate() : Instant.EPOCH; 
        
        String customerEmail = (event.getCustomerEmail() != null)
                            ? event.getCustomerEmail().toString() : "email-not-found@replay.com";
        // --- END OF CHECKS ---


        // Re-build the original event
        ShipmentCreatedEvent scheduledEvent = ShipmentCreatedEvent.newBuilder()
                .setOrderId(orderId)
                .setShipmentId(shipmentId)
                .setCustomerId(customerId)
                .setCustomerEmail(customerEmail) 
                .setCarrier(carrier)
                .setTrackingNumber(trackingNumber)
                .setShipmentDate(shipmentDate)
                .setEstimatedDeliveryDate(estimatedDelivery)
                .setTimestamp(Instant.now())
                .setReplayId(event.getReplayId())
                .build();

        // Save the re-published event to the outbox
        String payload = serialize(scheduledEvent);
        saveToOutbox(shippingScheduledTopic, orderId, payload);
        log.info("REPLAY: Re-published ShipmentCreatedEvent for order {}", orderId);

        // Also update saga state to show we saw the replay
        updateSagaState(orderId, "ORDER_SHIPPED", originalShipment.getCarrier(), originalShipment.getTrackingNumber(), "Replay of original event");
    }

    
    private void updateSagaState(Long orderId, String status, String carrier, String trackingNumber, String reason) {
        SagaState sagaState = sagaStateRepository.findByOrderId(orderId).orElse(new SagaState());
        sagaState.setOrderId(orderId);
        sagaState.setStatus(status);
        sagaState.setCarrier(carrier);
        sagaState.setTrackingNumber(trackingNumber);
        sagaState.setFailureReason(reason);
        sagaState.setLastUpdated(Instant.now());
        sagaStateRepository.save(sagaState);
        log.info("Saga state for orderId {} updated to {}", orderId, status);
    }
    
    private void saveToOutbox(String topic, Long orderId, String payload) {
        if (payload == null) {
            throw new RuntimeException("Failed to serialize Avro event for orderId: " + orderId);
        }
        ShippingOutboxEvent outboxEvent = ShippingOutboxEvent.builder()
                .eventId(UUID.randomUUID())
                .topic(topic)
                .eventKey(String.valueOf(orderId))
                .payload(payload)
                .createdAt(Instant.now())
                .build();
        outboxRepository.save(outboxEvent);
    }

    private String serialize(ShipmentCreatedEvent event) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonEncoder encoder = EncoderFactory.get().jsonEncoder(SCHEMA, out);
            WRITER.write(event, encoder);
            encoder.flush();
            out.close();
            return new String(out.toByteArray());
        } catch (IOException e) {
            log.error("Failed to serialize ShipmentCreatedEvent: {}", e.getMessage(), e);
            return null;
        }
    }
}