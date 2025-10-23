package com.retry.EventHandling.service.log;

import com.retry.EventHandling.persistence.mongodb.model.PaymentEventLog;
import com.retry.EventHandling.persistence.mongodb.repository.PaymentEventLogRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class PaymentLoggingService {
    private final PaymentEventLogRepository repository;

    public PaymentLoggingService(PaymentEventLogRepository repository) {
        this.repository = repository;
    }

    public void logEvent(String orderId, String eventType, String message, int attempt) {
        PaymentEventLog log = PaymentEventLog.builder()
                .orderId(orderId)
                .eventType(eventType)
                .message(message)
                .attempt(attempt)
                .timestamp(LocalDateTime.now())
                .build();
        repository.save(log);
    }
}