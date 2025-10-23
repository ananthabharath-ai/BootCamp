package com.inventory.mongodb.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.inventory.mongodb.models.OrderSagaState;

@Repository
public interface OrderSagaRepository extends MongoRepository<OrderSagaState,String> {
}