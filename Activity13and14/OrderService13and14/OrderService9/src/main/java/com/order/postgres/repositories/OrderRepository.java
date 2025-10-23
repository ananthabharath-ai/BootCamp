package com.order.postgres.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.postgres.model.Order;

public interface OrderRepository extends JpaRepository<Order,Long> {
}