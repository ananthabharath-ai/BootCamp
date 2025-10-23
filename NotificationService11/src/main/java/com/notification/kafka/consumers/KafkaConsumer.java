package com.notification.kafka.consumers;

import com.notification.services.NotificationService;
import com.Shipping.model.ShipmentCreatedEvent; // The Avro-generated class
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumer {

	@Autowired
    private NotificationService notificationService;

    /*
      Listens for the ShipmentCreatedEvent (named as such in your Avro file), 
      which is the trigger to send a customer notification.
     */
    @KafkaListener(
        topics = "${app.kafka.topic.shipping-scheduled}", 
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleShipmentScheduledEvent(ShipmentCreatedEvent event) {
        log.info("Received ShipmentCreatedEvent for orderId: {}", event.getOrderId());
        try {
            // Trigger the notification logic in the service class
            notificationService.sendShipmentNotification(event);
        } catch (Exception e) {
            log.error("Unhandled exception while processing shipment notification for orderId: {}", event.getOrderId(), e.getMessage());
            // In a real system, a robust error handler would move this message to a Dead Letter Queue (DLQ).
        }
    }
}