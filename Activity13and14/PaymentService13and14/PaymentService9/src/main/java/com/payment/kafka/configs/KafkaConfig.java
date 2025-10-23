package com.payment.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
	
	@Value("${app.kafka.topic.order-created}")
	private String orderTopic;
	
	
	@Value("${app.kafka.topic.payment-processed}")
	private String paymentSuccessTopic;
	
	
	@Value("${app.kafka.topic.payment-failed}")
	private String paymentFailureTopic;
	
	@Bean
	NewTopic orderCreatedTopic() {
		return TopicBuilder
				.name(orderTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
	
	@Bean
	NewTopic paymentProcessedTopic() {
		return TopicBuilder
				.name(paymentSuccessTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
	
	@Bean
	NewTopic paymentFailedTopic() {
		return TopicBuilder
				.name(paymentFailureTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
}

/*
app.kafka.topic.order-created=order-created9
app.kafka.topic.payment-processed=payment-processed9
app.kafka.topic.payment-failed=payment-failed9
*/