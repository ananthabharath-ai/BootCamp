package com.retry.EventHandling.persistence.mongodb.repository;

import com.retry.EventHandling.persistence.mongodb.model.PaymentEventLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentEventLogRepository extends MongoRepository<PaymentEventLog, String> {
}