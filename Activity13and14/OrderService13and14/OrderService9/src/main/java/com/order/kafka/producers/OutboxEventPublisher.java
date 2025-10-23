package com.order.kafka.producers;

import java.io.IOException; // Import IOException
import java.util.List;

import org.apache.avro.Schema; // Import Schema
import org.apache.avro.io.Decoder; // Import Decoder
import org.apache.avro.io.DecoderFactory; // Import DecoderFactory
import org.apache.avro.specific.SpecificDatumReader; // Import SpecificDatumReader
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate; // Import KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.order.model.OrderCreatedEvent; // Import Avro event
import com.order.postgres.model.OutBox;
import com.order.postgres.repositories.OutboxEventRepository;


@Component
public class OutboxEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);

 // --- ADDED: Configuration Properties ---
    @Value("${app.kafka.topic.order-created}")
    private String orderCreatedTopic;
    
    @Autowired
    private OutboxEventRepository outboxEventRepository;

    // --- REMOVE OrderRepository ---
    // @Autowired
    // private OrderRepository orderRepository;

    // --- REMOVE OrderEventProducer, ADD KafkaTemplate ---
    // @Autowired
    // private OrderEventProducer orderEventProducer;
    
    @Autowired
    private KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate; // Use specific template

    // We need these to parse the JSON string back into an Avro object
    private static final Schema SCHEMA = OrderCreatedEvent.getClassSchema();
    private static final SpecificDatumReader<OrderCreatedEvent> READER = new SpecificDatumReader<>(SCHEMA);

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishEvents() {
        List<OutBox> events = outboxEventRepository.findTop10ByOrderByCreatedAtAsc();
        if (events.isEmpty()) {
        	log.debug("No new events found in outbox.");
            return;
        }

        log.info("Found {} events in outbox to publish", events.size());

        for (OutBox event : events) {
            try {
                // 1. Get the JSON payload from the outbox event
                String payloadJson = event.getPayload();

                // 2. Deserialize the JSON string back into an Avro object
                OrderCreatedEvent avroEvent = deserialize(payloadJson);
                
                if (avroEvent == null) {
                    log.warn("Failed to deserialize payload for event {}, skipping.", event.getEventId());
                    // Maybe delete event to avoid poison pill
                    outboxEventRepository.delete(event);
                    continue;
                }

                // 3. Send the Avro object directly to Kafka
                // We need to know the topic name here
                // Note: You must update your producer config to serialize OrderCreatedEvent
                kafkaTemplate.send(orderCreatedTopic, 
                                   String.valueOf(avroEvent.getOrderId()), 
                                   avroEvent);

                // 4. Delete the event from the outbox table *after* successful send
                outboxEventRepository.delete(event);

                log.info("Successfully published event {} for order {}", 
                         event.getEventId(), event.getAggregateId());

            } catch (Exception e) {
                log.error("Failed to publish event {}: {}", event.getEventId(), e.getMessage(), e);
                // The transaction will roll back, and we will retry
            }
        }
    }

    // Helper to deserialize Avro JSON string
    private OrderCreatedEvent deserialize(String json) {
        try {
            Decoder decoder = DecoderFactory.get().jsonDecoder(SCHEMA, json);
            return READER.read(null, decoder);
        } catch (IOException e) {
            log.error("Failed to deserialize Avro JSON: {}", e.getMessage());
            return null;
        }
    }
}