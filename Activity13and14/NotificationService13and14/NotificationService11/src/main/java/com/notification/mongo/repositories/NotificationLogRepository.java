package com.notification.mongo.repositories;

import com.notification.mongo.model.NotificationLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional; // --- ADD THIS ---

public interface NotificationLogRepository extends MongoRepository<NotificationLog, String> {

    // --- ADD THIS METHOD ---
    /*
      Finds a log by orderId and type to check if we've sent this notification before.
      This is our idempotency check.
     */
    Optional<NotificationLog> findByOrderIdAndNotificationType(Long orderId, String notificationType);
}