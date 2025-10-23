package com.ordercreate.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "order_events5combine")
@Data
public class OrderEvent {
	
	@Id
	private String id;
	private Long orderId;
	private String eventType;
	private Object eventData;
	private Instant timestamp;
}