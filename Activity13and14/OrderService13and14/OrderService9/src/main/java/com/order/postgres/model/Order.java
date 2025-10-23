package com.order.postgres.model;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Data;

@Entity
@Table(name= "orders9")
@Data
public class Order {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment to get the order id for each request
	private Long orderId;
	
	private String customerId;
	private String email;
	private String address;
	private Double totalAmount;
	private String status;
	private String orderDate;

	
	@Transient
    private List<OrderItemDto> items; // Only for event, not persisted
}