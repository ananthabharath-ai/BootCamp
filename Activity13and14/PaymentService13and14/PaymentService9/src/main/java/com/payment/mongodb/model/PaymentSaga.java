package com.payment.mongodb.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Data;


@Document(collection = "payment_saga9")
@Data
@Builder
public class PaymentSaga {
	
	@Id
	private String id;
	private Long orderId;
	private String customerId;
	private int attempts;
	private String status; // Processed / Failed
	private Instant lastUpdated;
}