package com.payment.mongodb.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "payment_attempts7")
@Data
public class PaymentAttempt {
	
	@Id
	private String id;
	private String orderId;
	private int attemptNumber;
	private String status; // e.g., "ATTEMPTING", "SUCCESS", "FAILURE"
	private String reason;
	private Instant timeStamp; // Details on failure
}