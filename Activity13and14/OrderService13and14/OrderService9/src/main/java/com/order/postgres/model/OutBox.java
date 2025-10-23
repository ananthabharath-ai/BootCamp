package com.order.postgres.model;

import java.time.Instant;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "outbox_events_13")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutBox {
	
	
	@Id
	@Type(type = "org.hibernate.type.UUIDCharType") // Store UUID as CHAR for readability
	private UUID eventId;
	
	@Column(nullable = false)
	private String eventType; // e.g., "ORDER_CREATED"
	
	@Column(nullable = false)
	private Long aggregateId; // This will be the orderId
	
	@Column(nullable = false)
	private Instant createdAt;
	
	// Store the full event payLoad here
    // Using @Lob and "TEXT" to allow for very large strings
	@Lob
    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;
}