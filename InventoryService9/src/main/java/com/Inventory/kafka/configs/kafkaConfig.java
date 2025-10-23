package com.Inventory.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class kafkaConfig {

	@Value("${app.kafka.topic.payment-processed}")
	private String paymentProcessedTopic;
	
	@Value("${app.kafka.topic.inventory-reserved}")
	private String InventoryReservedTopic;
	
	@Value("${app.kafka.topic.inventory-reservation-failed}")
	private String InventoryReservationFailedTopic;
	
	@Bean
	NewTopic paymentProcessed() {
		return TopicBuilder.name(paymentProcessedTopic)
							.partitions(1)
							.replicas(1)
							.build();
	}
	
	@Bean
	NewTopic InventoryReserved() {
		return TopicBuilder.name(InventoryReservedTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
	
	@Bean
	NewTopic InventoryReservedFailed() {
		return TopicBuilder.name(InventoryReservationFailedTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
}

/*
#Incoming events
app.kafka.topic.payment-processed=payment-processed9
#outgoing events
app.kafka.topic.inventory-reserved=inventory-reserved9
app.kafka.topic.inventory-reservation-failed=inventory-failed9
*/