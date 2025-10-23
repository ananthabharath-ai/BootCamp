package com.Inventory.kafka.producers;

import com.Inventory.model.InventoryFailedEvent;
import com.Inventory.model.InventoryReservedEvent;
import com.Inventory.postgres.model.InventoryOutboxEvent;
import com.Inventory.postgres.repositories.InventoryOutboxEventRepository;
import org.apache.avro.Schema;
import org.apache.avro.io.Decoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Component
public class InventoryOutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(InventoryOutboxPublisher.class);

    @Autowired
    private InventoryOutboxEventRepository outboxRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.inventory.outbox.batch.size:10}")
    private int batchSize;

    // --- Deserializers for both possible event types ---
    private static final SpecificDatumReader<InventoryReservedEvent> RESERVED_READER =
            new SpecificDatumReader<>(InventoryReservedEvent.getClassSchema());
    private static final Schema RESERVED_SCHEMA = InventoryReservedEvent.getClassSchema();
    
    private static final SpecificDatumReader<InventoryFailedEvent> FAILED_READER =
            new SpecificDatumReader<>(InventoryFailedEvent.getClassSchema());
    private static final Schema FAILED_SCHEMA = InventoryFailedEvent.getClassSchema();


    @Scheduled(fixedDelayString = "${app.inventory.outbox.poll.delay.ms:5000}")
    @Transactional
    public void publishEvents() {
        List<InventoryOutboxEvent> events = outboxRepository.findTopNByOrderByCreatedAtAsc(batchSize);

        if (events.isEmpty()) {
            log.debug("No inventory outbox events to publish.");
            return;
        }

        log.info("Found {} inventory outbox events to publish", events.size());

        for (InventoryOutboxEvent event : events) {
            try {
                Object avroEvent = null;
                
                // --- This is the key logic ---
                if ("INVENTORY_RESERVED".equals(event.getEventType())) {
                    avroEvent = deserialize(event.getPayload(), RESERVED_READER, RESERVED_SCHEMA);
                } else if ("INVENTORY_RESERVATION_FAILED".equals(event.getEventType())) {
                    avroEvent = deserialize(event.getPayload(), FAILED_READER, FAILED_SCHEMA);
                } else {
                    log.warn("Unknown event type in inventory outbox: {}", event.getEventType());
                }
                // --- End key logic ---

                if (avroEvent != null) {
                    kafkaTemplate.send(event.getTopic(), event.getEventKey(), avroEvent);
                } else {
                     log.warn("Deserialization failed for event {}, skipping as poison pill.", event.getEventId());
                }

                outboxRepository.delete(event);
                
            } catch (Exception e) {
                log.error("Failed to publish inventory outbox event {}: {}", event.getEventId(), e.getMessage(), e);
            }
        }
    }

    // Generic deserialize helper
    private <T> T deserialize(String json, SpecificDatumReader<T> reader, Schema schema) {
        try {
            Decoder decoder = DecoderFactory.get().jsonDecoder(schema, json);
            return reader.read(null, decoder);
        } catch (IOException e) {
            log.error("Failed to deserialize Avro JSON: {}", e.getMessage());
            return null;
        }
    }
}