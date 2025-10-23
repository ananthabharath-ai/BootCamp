package com.all.orderservice.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderEventRepository extends MongoRepository<OrderEventDocument, String> {
}