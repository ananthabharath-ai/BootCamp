package com.avro.AvroSchemaRegistry.producer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.avro.AvroSchemaRegistry.dto.OrderCreatedEvent;

@Service
public class OrderCreatedEventProducer {

    @Value("${topics.name}")
    private String topicName;

    @Autowired
    private KafkaTemplate<String, OrderCreatedEvent> template;

    public void send(OrderCreatedEvent orderEvent) {
        CompletableFuture<SendResult<String, OrderCreatedEvent>> future =
                template.send(topicName, UUID.randomUUID().toString(), orderEvent);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("Sent message: " + orderEvent +
                                   " to topic " + result.getRecordMetadata().topic() +
                                   " partition " + result.getRecordMetadata().partition() +
                                   " offset " + result.getRecordMetadata().offset());
            } else {
                System.err.println("Failed to send message: " + ex.getMessage());
            }
        });
    }
}