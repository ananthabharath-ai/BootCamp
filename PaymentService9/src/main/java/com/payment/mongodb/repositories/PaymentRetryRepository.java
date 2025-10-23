package com.payment.mongodb.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.payment.mongodb.model.PaymentRetryLog;

public interface PaymentRetryRepository extends MongoRepository<PaymentRetryLog,String> {
	Optional<PaymentRetryLog> findByOrderId(Long orderId);
}