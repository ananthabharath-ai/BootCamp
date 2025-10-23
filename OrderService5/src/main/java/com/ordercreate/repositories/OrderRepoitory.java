package com.ordercreate.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ordercreate.model.Order;

public interface OrderRepoitory extends JpaRepository<Order,Long> {
}