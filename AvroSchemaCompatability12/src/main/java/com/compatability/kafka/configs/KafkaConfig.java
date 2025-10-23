package com.compatability.kafka.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

	@Value("${app.kafka.topic.schema-compatabilty}")
	private String avroTopic;
	
	@Bean
	NewTopic avroTopicConfig() {
		return TopicBuilder
				.name(avroTopic)
				.partitions(1)
				.replicas(1)
				.build();
	}
}
//app.kafka.topic.schema-compatabilty=schema-evolution-12 ->topic for producer