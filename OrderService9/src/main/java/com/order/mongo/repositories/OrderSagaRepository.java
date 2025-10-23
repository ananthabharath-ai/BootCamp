package com.order.mongo.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.order.mongo.model.OrderSaga;

public interface OrderSagaRepository extends MongoRepository<OrderSaga,Long> {
}