package com.Shipping.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
	
	 @Value("${app.kafka.topic.inventory-reserved}")
	 private String inventoryReservedTopic;
	 
	 @Value("${app.kafka.topic.shipping-scheduled}")
	 private String shippingScheduled;
	 
	 @Bean
	 NewTopic InventoryReserved() {
		 return TopicBuilder.name(inventoryReservedTopic)
				 			.partitions(1)
				 			.replicas(1)
				 			.build();
	 }
	 
	 @Bean
	 NewTopic ShippingScheduled() {
		 return TopicBuilder.name(shippingScheduled)
				 			.partitions(1)
				 			.replicas(1)
				 			.build();
	 }
}

/*
#Incoming events
app.kafka.topic.inventory-reserved=inventory-reserved9
#outgoing events
app.kafka.topic.shipping-scheduled=shipping-scheduled9
*/