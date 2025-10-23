package com.Shipping.postgres.model;

import java.time.Instant;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shipments9")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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