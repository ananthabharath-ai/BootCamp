package com.retry.EventHandling.persistence.mongodb.model;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Builder
@Document(collection = "payment_event_logs")
public class PaymentEventLog {
    @Id
    private String id;
    private String orderId;
    private String eventType;
    private String message;
    private LocalDateTime timestamp;
    private int attempt;
}