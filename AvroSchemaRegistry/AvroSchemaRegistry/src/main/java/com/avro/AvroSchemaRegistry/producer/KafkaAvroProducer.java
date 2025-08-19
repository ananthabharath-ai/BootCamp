package com.avro.AvroSchemaRegistry.producer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import com.avro.AvroSchemaRegistry.dto.Employee;

@Service
public class KafkaAvroProducer {

    @Value("${topics.name}")
    private String topicName;

    @Autowired
    private KafkaTemplate<String, Employee> template;

    public void send(Employee employee) {
        CompletableFuture<SendResult<String, Employee>> future = template.send(topicName,UUID.randomUUID().toString(), employee);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("Sent message" + employee +  " to topic " + result.getRecordMetadata().topic() +
                                   " partition " + result.getRecordMetadata().partition() +
                                   " offset " + result.getRecordMetadata().offset());
            } else {
                System.err.println("Failed to send message: " + ex.getMessage());
            }
        });
    }
}