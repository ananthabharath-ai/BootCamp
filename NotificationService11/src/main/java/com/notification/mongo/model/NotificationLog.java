package com.notification.mongo.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Data;

@Document(collection = "notification_logs11")
@Data
@Builder
public class NotificationLog {
	
	@Id
	private String id;
	
	private Long orderId;
	private String customerEmail;
	private String notificationType;
	private String status;
	private String details;
	private Instant timestamp;
}

/*
1. Explanation of What This Class Stores
2. This `NotificationLog` class creates a new collection in MongoDB called `notification_logs11`.
   Each time your `notification-service` processes an event, it will create new document in this collection.
3. Example Document in MongoDB
4. If an email for order `11` is sent successfully, a document like this will be saved:

5. json
{
  "_id": ObjectId("6709a123b456c789d012e34f"),
  "orderId": 11,
  "customerEmail": "ananthabharath0@gmail.com",
  "notificationType": "ORDER_SHIPPED",
  "status": "SHIPPED",
  "details": "Shipment notification sent successfully.",
  "timestamp": "2025-10-10T14:30:15.123Z",
  "_class":  com.notification.mongo.model.NotificationLog"
}
6. docker exec -it mongo_payment_db mongosh -u root -p password --authenticationDatabase admin 
	-> command to open mongoshell in the cmd
*/