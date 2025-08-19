package com.avro.AvroSchemaRegistry.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.avro.AvroSchemaRegistry.dto.Employee;

@Service
public class KafkaAvroConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaAvroConsumer.class);

    @KafkaListener(topics = "${topics.name}")
    public void read(ConsumerRecord<String, Employee> consumerRecord) {
        String key = consumerRecord.key();
        Employee employee = consumerRecord.value();
        log.info("Avro message received for Key: {}, Value: {}", key, employee);
        System.out.println("Avro message recived for the key : " + key + " and value is : " + employee.toString());
    }
}