package com.Shipping.postgres.repositories;

import com.Shipping.postgres.model.ShippingOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface ShippingOutboxEventRepository extends JpaRepository<ShippingOutboxEvent, UUID> {

    @Query(value = "SELECT * FROM shipping_outbox_events13 ORDER BY created_at ASC LIMIT :batchSize FOR UPDATE SKIP LOCKED",
           nativeQuery = true)
    List<ShippingOutboxEvent> findTopNByOrderByCreatedAtAsc(@Param("batchSize") int batchSize);
}