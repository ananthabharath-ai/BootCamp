package com.Shipping.mongo.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "orders_saga9")
@Data
public class SagaState {
	
	@Id
	private String id;
	private Long orderId;
	private String status;
	
	 // Fields to be added by the shipping-service
	private String carrier;
	private String trackingNumber;
	
	// A general field for any errors in the saga
	private String failureReason;
	
	private Instant lastUpdated;
}