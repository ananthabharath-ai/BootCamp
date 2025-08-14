package com.kafka.BootCampConsumer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class kafkaListener {
		
	Logger logger = LoggerFactory.getLogger(kafkaListener.class);
	
	@KafkaListener(topics = "order.created",groupId="createdsings",concurrency = "3")
	public void consume(String message) {
		logger.info("Consumer consumed the message: ", message);
		System.out.println("Consumer1 consumed the message : " + message);
	}
}