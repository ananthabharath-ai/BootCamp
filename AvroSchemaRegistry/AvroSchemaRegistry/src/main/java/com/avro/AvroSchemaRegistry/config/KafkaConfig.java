package com.avro.AvroSchemaRegistry.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {
		
	@Value("${topics.name}")
	private String topicName;
	
	@Bean
	public NewTopic createTopic() {
		return new NewTopic(topicName, 3, (short) 1); // 3 partitions, replication factor 1
	}
}