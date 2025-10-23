package com.Shipping.postgres.model;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Data;

@Entity
@Table(name = "shipments9")
@Data
@Builder
public class Shipment {
	
	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	 private Long id;
	    
	 private String shipmentId;
	 private Long orderId;
	 private String customerId;
	 private String carrier;
	 private String trackingNumber;
	 private LocalDate estimatedDeliveryDate;
	 private Instant shipmentDate;
}