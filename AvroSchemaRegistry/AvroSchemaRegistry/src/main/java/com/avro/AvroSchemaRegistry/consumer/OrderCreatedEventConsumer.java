package com.avro.AvroSchemaRegistry.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.avro.AvroSchemaRegistry.dto.OrderCreatedEvent;

@Service
public class OrderCreatedEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedEventConsumer.class);

    @KafkaListener(topics = "${topics.name}")
    public void read(ConsumerRecord<String, OrderCreatedEvent> consumerRecord) {
        String key = consumerRecord.key();
        OrderCreatedEvent orderEvent = consumerRecord.value();

        log.info("Avro message received for Key: {}, Value: {}", key, orderEvent);
        System.out.println("Avro message received for the key: " + key + 
                           " and value is: " + orderEvent.toString());
    }
}