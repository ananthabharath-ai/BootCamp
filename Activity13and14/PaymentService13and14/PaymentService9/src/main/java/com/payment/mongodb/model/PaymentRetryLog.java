package com.payment.mongodb.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Builder;
import lombok.Data;


@Document(collection =  "paymentretry9")
@Data
@Builder
public class PaymentRetryLog {
	
	@Id
	private String id;
	private Long orderId;
	private String customerId;
	private int attempt;
	private String status; //pending
	private String reason;
	private Instant lastUpdated;
}