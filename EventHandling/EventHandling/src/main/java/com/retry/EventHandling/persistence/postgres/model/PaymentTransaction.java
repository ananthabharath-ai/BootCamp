package com.retry.EventHandling.persistence.postgres.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderId;

    @Column(nullable = true)
    private String gatewayPaymentId;

    private Double amount;
    private LocalDateTime transactionDate;
    private String status;
}