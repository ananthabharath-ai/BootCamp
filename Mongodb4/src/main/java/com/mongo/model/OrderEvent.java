package com.mongo.model;

import java.time.LocalDateTime;

public class OrderEvent {
	
	private String eventName;
	private LocalDateTime timestamp;
	private String details;
	
	public OrderEvent() {
	}

	public OrderEvent(String eventName, LocalDateTime timestamp, String details) {
		super();
		this.eventName = eventName;
		this.timestamp = timestamp;
		this.details = details;
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public String getDetails() {
		return details;
	}

	public void setDetails(String details) {
		this.details = details;
	}

	@Override
	public String toString() {
		return "OrderEvent [eventName=" + eventName + ", timestamp=" + timestamp + ", details=" + details + "]";
	}
}