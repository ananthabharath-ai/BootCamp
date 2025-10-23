package com.notification.services;

import java.time.Instant;
import java.util.Optional; // --- ADD THIS ---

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

    public void sendShipmentNotification(ShipmentCreatedEvent event) {

        Long orderId = event.getOrderId();
        String customerEmail = event.getCustomerEmail().toString();
        
        // --- 1. REPLAY ENGINE CHECK ---
        // This is the core of Activity 13
        if (event.getReplayId() != null) {
            log.warn("REPLAY DETECTED for order {}. Replay ID: {}. Skipping email notification.",
                     orderId, event.getReplayId());
            
            // We still log that we *saw* the replay, but we don't send an email.
            logNotification(orderId, customerEmail, "REPLAY_SKIPPED", "Replay event processed, no email sent.");
            return; // --- EXIT ---
        }

        // --- 2. IDEMPOTENCY CHECK ---
        // This prevents duplicate emails if Kafka sends the *same* (non-replay) event twice.
        Optional<NotificationLog> existingLog = notificationLogRepository
                .findByOrderIdAndNotificationType(orderId, "ORDER_SHIPPED");
        
        if (existingLog.isPresent()) {
            log.warn("DUPLICATE message for already-processed notification for order {}. Skipping email.", orderId);
            return; // --- EXIT ---
        }
        
        // --- 3. (Original Logic) PROCEED WITH SENDING EMAIL ---
        log.info("Preparing shipment notification for orderId: {} to email: {}", orderId, customerEmail);
        try {
            // 1. Create the email message
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("no-reply@my-oms-bootcamp.com");
            message.setTo(customerEmail);
            message.setSubject("Your Order #" + orderId + " Has Shipped!");
            
            // 2. Build the email body
            String emailBody = String.format(
                "Dear Customer,\n\n" +
                "Good news! Your order #%d has been shipped via %s.\n\n" +
                "You can track your package using the tracking number: %s\n" +
                "Estimated delivery date: %s\n\n" +
                "Thank you for your purchase!",
                orderId,
                event.getCarrier().toString(),
                event.getTrackingNumber().toString(),
                event.getEstimatedDeliveryDate().toString()
            );
            message.setText(emailBody);

            // 3. Send the email (MailHog will catch this)
            mailSender.send(message);
            log.info("Successfully sent shipment notification email for orderId: {}", orderId);

            // 4. Log the success to MongoDB (this log entry is what the idempotency check looks for)
            logNotification(orderId, customerEmail, "SHIPPED", "Shipment notification sent successfully.");

        } catch (Exception e) {
            log.error("Failed to send shipment notification for orderId: {}", orderId, e);
            // 4. Log the failure
            logNotification(orderId, customerEmail, "FAILED", e.getMessage());
        }
    }

    private void logNotification(Long orderId, String email, String status, String details) {
        NotificationLog logEntry = NotificationLog.builder()
                .orderId(orderId)
                .customerEmail(email)
                .notificationType("ORDER_SHIPPED") // This is the key for the idempotency check
                .status(status)
                .details(details)
                .timestamp(Instant.now())
                .build();
        notificationLogRepository.save(logEntry);
    }
}