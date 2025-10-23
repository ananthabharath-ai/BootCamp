package com.outbox.postgres.model;

import java.time.Instant;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "outbox_event13")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutboxEventEntity {
	
	@Id
	@Column(name = "event_id",nullable = false,updatable = false)
	private String eventId;
	
	@Column(name = "order_id",nullable = false)
	private String orderId;
	
	@Column(name = "event_type",nullable = false)
	private String eventType;
	
	
	@Column(name = "description")
	private String description;
	
	@Column(name = "timestamp",nullable = false)
	private Instant timestamp;
	
	
	@Column(name = "replay")
	private boolean replay;
	
	@PrePersist
	public void persist() {
		if(eventId == null) {
			this.eventId = UUID.randomUUID().toString();
		}
		if(timestamp == null) {
			this.timestamp = Instant.now();
		}
	}
}