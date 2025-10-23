package com.Inventory.postgres.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Inventory.postgres.model.InventoryItem;

public interface InventoryRepository extends JpaRepository<InventoryItem,String> {
}