package com.notification.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

	@Value("${app.kafka.topic.shipping-scheduled}")
	private String shippingScheduledTopic;
	
	@Bean
	NewTopic ShippingScheduled() {
		return TopicBuilder
				.name(shippingScheduledTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
}

//app.kafka.topic.shipping-scheduled=shipping-scheduled9