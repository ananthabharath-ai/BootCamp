package com.payment.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

	// Topic for consuming order creation events
	@Bean
	NewTopic orderCreatedTopic() {
		return TopicBuilder
				.name("order-created-paymentservice7")
				.partitions(1)
				.replicas(1)
				.build();
	}

    // Topic for publishing successful payment events
    @Bean
    NewTopic paymentProcessedTopic() {
		return TopicBuilder
				.name("payment-processed-events")
				.partitions(1)
				.replicas(1)
				.build();
	}
	
	// Topic for publishing failed payment events
	@Bean
	NewTopic paymentFailedTopic() {
		return TopicBuilder
				.name("payment-failed-events")
				.partitions(1)
				.replicas(1)
				.build();
	}
}