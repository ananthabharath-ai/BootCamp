package com.inventory.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topic.order-created}")
    private String orderCreatedTopic;

    @Value("${app.kafka.topic.inventory-reserve-requested}")
    private String inventoryReserveRequestedTopic;

    @Value("${app.kafka.topic.order-cancelled}")
    private String orderCancelledTopic;

    @Bean
    NewTopic orderCreatedTopic() {
        return TopicBuilder.name(orderCreatedTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic inventoryReserveRequestedTopic() {
        return TopicBuilder.name(inventoryReserveRequestedTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    NewTopic orderCancelledTopic() {
        return TopicBuilder.name(orderCancelledTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}