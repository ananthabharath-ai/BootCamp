package com.Shipping.mongo.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.Shipping.mongo.model.SagaState;

public interface SagaStateRepository extends MongoRepository<SagaState,String> {
	Optional<SagaState> findByOrderId(Long orderId);
}