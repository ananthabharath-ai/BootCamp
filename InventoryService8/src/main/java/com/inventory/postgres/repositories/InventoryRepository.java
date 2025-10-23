package com.inventory.postgres.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inventory.postgres.model.Inventory;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory,String> {
}