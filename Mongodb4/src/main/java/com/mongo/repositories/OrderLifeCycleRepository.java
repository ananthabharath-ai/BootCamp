package com.mongo.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mongo.model.OrderLifecycleDocument;

public interface OrderLifeCycleRepository extends MongoRepository<OrderLifecycleDocument,String> {
	Optional<OrderLifecycleDocument>findByOrderId(String orderId);
}