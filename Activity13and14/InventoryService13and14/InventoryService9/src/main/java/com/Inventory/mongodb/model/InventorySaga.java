package com.Inventory.mongodb.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "orders_saga9")
@Data
public class InventorySaga {

	@Id
	private String id;
	private Long orderId;
	private String status;
	private String reason; // Will be null on success
	private Instant lastUpdated;
}

/*
This shows the lifecycle of a single order's document in your `orders_saga9` collection.
1.  **After `order-service` runs:**
    ```json
    {
      "_id": "ORD-12345",
      "orderId": "ORD-12345",
      "status": "ORDER_CREATED",
      "lastUpdated": "2025-10-10T12:00:00Z"
    }
    ```

2.  **After `payment-service` runs successfully:**
    ```json
    {
      "_id": "ORD-12345",
      "orderId": "ORD-12345",
      "status": "PAYMENT_COMPLETED",
      "lastUpdated": "2025-10-10T12:00:05Z"
    }
    ```

3.  **After `inventory-service` runs (SUCCESS):**
    The `inventory-service` finds the document above and updates it.
    ```json
    {
      "_id": "ORD-12345",
      "orderId": "ORD-12345",
      "status": "INVENTORY_RESERVED",
      "lastUpdated": "2025-10-10T12:00:07Z"
    }
    

*/