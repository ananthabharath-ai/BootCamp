package com.Inventory.postgres.repositories;

import com.Inventory.postgres.model.InventoryOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface InventoryOutboxEventRepository extends JpaRepository<InventoryOutboxEvent, UUID> {

    @Query(value = "SELECT * FROM inventory_outbox_events_13 ORDER BY created_at ASC LIMIT :batchSize FOR UPDATE SKIP LOCKED",
           nativeQuery = true)
    List<InventoryOutboxEvent> findTopNByOrderByCreatedAtAsc(@Param("batchSize") int batchSize);
}