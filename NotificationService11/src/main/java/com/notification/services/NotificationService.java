package com.notification.services;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.Shipping.model.ShipmentCreatedEvent; // The Avro-generated class
import com.notification.mongo.model.NotificationLog;
import com.notification.mongo.repositories.NotificationLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

	@Autowired
    private NotificationLogRepository notificationLogRepository;
   
	private final JavaMailSender mailSender; // Injected by Spring Boot Mail starter

    /*
    	Processes the shipment event to send a notification email.
     	The event containing shipment details.
     */
    public void sendShipmentNotification(ShipmentCreatedEvent event) {

    	String customerEmail = event.getCustomerEmail().toString();
        Long orderId = event.getOrderId();
        String trackingNumber = event.getTrackingNumber().toString();

        log.info("Preparing shipment notification for orderId: {} to email: {}", orderId, customerEmail);

        try {
            // 1. Create the email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("no-reply@my-oms-bootcamp.com");
            message.setTo(customerEmail);
            message.setSubject("Your Order #" + orderId + " Has Shipped!");
            
            // 2. Build the email body from the event data
            String emailBody = String.format(
                "Dear Customer,\n\n" +
                "Good news! Your order #%d has been shipped via %s.\n\n" +
                "You can track your package using the tracking number: %s\n" +
                "Estimated delivery date: %s\n\n" +
                "Thank you for your purchase!",
                orderId,
                event.getCarrier().toString(),
                trackingNumber,
                event.getEstimatedDeliveryDate().toString()
            );
            message.setText(emailBody);

            // 3. Send the email (MailHog will catch this)
            mailSender.send(message);
            log.info("Successfully sent shipment notification email for orderId: {}", orderId);

            // 4. Log the successful notification to MongoDB
            logNotification(orderId, customerEmail, "SHIPPED", "Shipment notification sent successfully.");

        } catch (Exception e) {
            log.error("Failed to send shipment notification for orderId: {}", orderId, e);
            // 4. Log the failed notification attempt to MongoDB
            logNotification(orderId, customerEmail, "FAILED", e.getMessage());
        }
    }

    // Helper method to save a log entry to the MongoDB 'notification_logs11' collection.
    private void logNotification(Long orderId, String email, String status, String details) {
        NotificationLog logEntry = NotificationLog.builder()
                .orderId(orderId)
                .customerEmail(email)
                .notificationType("ORDER_SHIPPED")
                .status(status)
                .details(details)
                .timestamp(Instant.now())
                .build();
        notificationLogRepository.save(logEntry);
    }
}