package com.payment.mongodb.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.payment.mongodb.model.PaymentAttempt;

public interface PaymentAttemptRepository extends MongoRepository<PaymentAttempt,String> {
}