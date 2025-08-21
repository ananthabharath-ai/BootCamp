package com.avro.SchemaRegistry.producer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.avro.SchemaRegistry.dto.OrderEvent;

@Service
public class OrderCreatedEventProducer {

    @Value("${topics.name}")
    private String topicName;

    @Autowired
    private KafkaTemplate<String, OrderEvent> template;

    public void send(OrderEvent orderEvent) {
        CompletableFuture<SendResult<String, OrderEvent>> future =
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