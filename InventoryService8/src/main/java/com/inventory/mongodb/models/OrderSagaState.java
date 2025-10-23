package com.inventory.mongodb.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection =  "order_saga_state8")
@Data
public class OrderSagaState {
	
	@Id
	private String orderId;
	private String status;
}	