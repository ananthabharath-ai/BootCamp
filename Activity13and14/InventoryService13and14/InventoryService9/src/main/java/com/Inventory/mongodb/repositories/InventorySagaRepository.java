package com.Inventory.mongodb.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.Inventory.mongodb.model.InventorySaga;

public interface InventorySagaRepository extends MongoRepository<InventorySaga, String> {

    Optional<InventorySaga> findByOrderId(Long orderId);
}