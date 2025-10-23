package com.all.orderservice.repository;

import com.all.orderservice.dto.order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<order, String> {
	boolean existsById(CharSequence orderId);
}