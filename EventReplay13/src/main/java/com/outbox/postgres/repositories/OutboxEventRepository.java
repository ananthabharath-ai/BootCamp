package com.outbox.postgres.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.outbox.postgres.model.OutboxEventEntity;

public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, String> {
	List<OutboxEventEntity> findByReplayFalse();
}