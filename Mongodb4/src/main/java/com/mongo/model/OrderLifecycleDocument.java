package com.mongo.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "orderlife_cycle4")
public class OrderLifecycleDocument {
	
	@Id
	private String id;
	private String orderId;
	private List<OrderEvent>events = new ArrayList<>();
	
	public OrderLifecycleDocument() {
	}

	public OrderLifecycleDocument(String orderId) {
		this.orderId = orderId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public List<OrderEvent> getEvents() {
		return events;
	}

	public void setEvents(List<OrderEvent> events) {
		this.events = events;
	}

	@Override
	public String toString() {
		return "OrderLifeCycleDocument [id=" + id + ", orderId=" + orderId + ", events=" + events + "]";
	}
}