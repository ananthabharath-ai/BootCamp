package com.Shipping.kafka.producers;

import com.Shipping.model.ShipmentCreatedEvent;
import com.Shipping.postgres.model.ShippingOutboxEvent;
import com.Shipping.postgres.repositories.ShippingOutboxEventRepository;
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
public class ShippingOutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(ShippingOutboxPublisher.class);

    @Autowired
    private ShippingOutboxEventRepository outboxRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.shipping.outbox.batch.size:10}")
    private int batchSize;

    // --- We only need ONE reader ---
    private static final SpecificDatumReader<ShipmentCreatedEvent> READER =
            new SpecificDatumReader<>(ShipmentCreatedEvent.getClassSchema());
    private static final Schema SCHEMA = ShipmentCreatedEvent.getClassSchema();

    @Scheduled(fixedDelayString = "${app.shipping.outbox.poll.delay.ms:5000}")
    @Transactional
    public void publishEvents() {
        List<ShippingOutboxEvent> events = outboxRepository.findTopNByOrderByCreatedAtAsc(batchSize);

        if (events.isEmpty()) {
            log.debug("No shipping outbox events to publish.");
            return;
        }

        log.info("Found {} shipping outbox events to publish", events.size());

        for (ShippingOutboxEvent event : events) {
            try {
                ShipmentCreatedEvent avroEvent = deserialize(event.getPayload());

                if (avroEvent != null) {
                    kafkaTemplate.send(event.getTopic(), event.getEventKey(), avroEvent);
                } else {
                     log.warn("Deserialization failed for event {}, skipping as poison pill.", event.getEventId());
                }

                outboxRepository.delete(event);
                
            } catch (Exception e) {
                log.error("Failed to publish shipping outbox event {}: {}", event.getEventId(), e.getMessage(), e);
            }
        }
    }

    private ShipmentCreatedEvent deserialize(String json) {
        try {
            Decoder decoder = DecoderFactory.get().jsonDecoder(SCHEMA, json);
            return READER.read(null, decoder);
        } catch (IOException e) {
            log.error("Failed to deserialize ShipmentCreatedEvent JSON: {}", e.getMessage());
            return null;
        }
    }
}