package com.Shipping.postgres.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Shipping.postgres.model.Shipment;

public interface ShipmentRepository extends JpaRepository<Shipment,Long> {
}