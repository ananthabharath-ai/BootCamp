package com.payment.mongodb.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.payment.mongodb.model.PaymentSaga;

public interface PaymentSagaRepository extends MongoRepository<PaymentSaga,String> {
}