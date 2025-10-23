package com.Shipping.postgres.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shipping_outbox_events13")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingOutboxEvent {

    @Id
    private UUID eventId;

    @Column(nullable = false)
    private String topic; // The Kafka topic to send to

    @Column(nullable = false)
    private String eventKey; // The orderId

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload; // The full Avro JSON payload

    @Column(nullable = false)
    private Instant createdAt;
}