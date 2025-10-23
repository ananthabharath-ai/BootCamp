package com.retry.EventHandling.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentProcessedEvent {
    private String orderId;
    private String paymentId;
    private Double amount;
    private String status;
}