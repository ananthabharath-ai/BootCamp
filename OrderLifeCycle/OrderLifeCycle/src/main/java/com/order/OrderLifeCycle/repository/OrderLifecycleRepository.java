package com.order.OrderLifeCycle.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.order.OrderLifeCycle.model.OrderLifecycleDocument;

public interface OrderLifecycleRepository extends MongoRepository<OrderLifecycleDocument, String> {
    OrderLifecycleDocument findByOrderId(String orderId);
}