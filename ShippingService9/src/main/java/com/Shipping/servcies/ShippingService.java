package com.Shipping.servcies;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Inventory.model.InventoryReservedEvent;
import com.Shipping.kafka.producers.ShippingProducer;
import com.Shipping.model.ShipmentCreatedEvent;
import com.Shipping.mongo.model.SagaState;
import com.Shipping.mongo.repositories.SagaStateRepository;
import com.Shipping.postgres.model.Shipment;
import com.Shipping.postgres.repositories.ShipmentRepository;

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
	private  ShippingProducer eventProducer;
    
	private final Random random = new Random();

    @Transactional
    public void scheduleShipment(InventoryReservedEvent event) {
        Long orderId = event.getOrderId();
        log.info("Processing shipment for orderId: {}", orderId);

        try {
            // 1. Update saga state to show we've started processing
            updateSagaState(orderId, "SCHEDULING_SHIPMENT", null, null, null);

            // 2. Simulate booking a carrier and getting tracking info
            String carrier = random.nextBoolean() ? "BlueDart" : "Delhivery";
            String trackingNumber = carrier.substring(0, 2).toUpperCase() + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
            LocalDate estimatedDelivery = LocalDate.now().plusDays(random.nextInt(3) + 3); // 3 to 5 days from now

            // 3. Create and save the shipment record to our private PostgreSQL database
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

            // 4. Update the saga state to the final success status in MongoDB
            updateSagaState(orderId, "ORDER_SHIPPED", carrier, trackingNumber, null);

            // 5. Emit the final success event to Kafka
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
                    .build();

            eventProducer.ShippingScheduledEvent(scheduledEvent);

        } catch (Exception e) {
            log.error("Failed to schedule shipment for orderId: {}. Reason: {}", orderId, e.getMessage());
            // Update saga state to reflect the failure
            updateSagaState(orderId, "SHIPMENT_FAILED", null, null, e.getMessage());
            // In a real system, you might emit a ShipmentFailedEvent here for compensation
        }
    }

    
    //Updates the shared saga state document in MongoDB.
    private void updateSagaState(Long orderId, String status, String carrier, String trackingNumber, String reason) {
        SagaState sagaState = sagaStateRepository.findById(orderId).orElse(new SagaState());
        sagaState.setOrderId(orderId);
        sagaState.setStatus(status);
        sagaState.setCarrier(carrier);
        sagaState.setTrackingNumber(trackingNumber);
        sagaState.setFailureReason(reason);
        sagaState.setLastUpdated(Instant.now());
        sagaStateRepository.save(sagaState);
        log.info("Saga state for orderId {} updated to {}", orderId, status);
    }
}