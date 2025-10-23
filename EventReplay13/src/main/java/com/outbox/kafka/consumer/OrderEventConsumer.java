package com.outbox.kafka.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.outbox.model.OrderEvent;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class OrderEventConsumer {
	
	@KafkaListener(topics = "${app.kafka.topic.outbox-pattern}",groupId = "${spring.kafka.consumer.group-id}")
	public void consume(OrderEvent event) {
		log.info("Consumed event: {} | OrderId: {} | Type: {} | Replay: {}",
				event.getEventId(),
				event.getOrderId(),
				event.getEventType(),
				event.getReplay());
	}
}