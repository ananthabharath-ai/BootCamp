package com.order.postgres.model;

import lombok.Data;

@Data
public class OrderItemDto{
	private String productId;
	private Integer quantity;
	private Double Price;
}