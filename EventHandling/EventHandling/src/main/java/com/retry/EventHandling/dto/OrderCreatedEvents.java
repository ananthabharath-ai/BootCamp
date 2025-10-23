package com.retry.EventHandling.dto;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

//This class maps to the JSON you send from Postman
@Data
public class OrderCreatedEvents {
	private String orderId;
	private String customerId;
	private String orderDate;
	private Double totalAmount;
	private String address;
	private String status;
}