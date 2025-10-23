package com.ordercreate.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.ordercreate.model.OrderEvent;

public interface OrderEventRepository extends MongoRepository<OrderEvent,String> {
}