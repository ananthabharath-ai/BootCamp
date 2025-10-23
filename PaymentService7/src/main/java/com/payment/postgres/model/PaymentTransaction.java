package com.payment.postgres.model;

import java.time.Instant;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "payment_transactions7")
@Data
public class PaymentTransaction {

	@Id
	@GeneratedValue(strategy =  GenerationType.IDENTITY)
	private Long id;
	
	@Column(unique = true,nullable = false)
	private String orderId;
	
	private String status;  // e.g., "COMPLETED", "FAILED"
	
	private Instant lastUpdated;
}