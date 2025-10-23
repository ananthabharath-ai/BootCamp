package com.order.postgres.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.postgres.model.OutBox;

public interface OutboxEventRepository extends JpaRepository<OutBox,UUID> {
	List<OutBox>findTop10ByOrderByCreatedAtAsc();
}