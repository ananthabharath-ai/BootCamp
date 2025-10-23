package com.outbox.kafka.producer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.outbox.model.OrderEvent;
import com.outbox.postgres.model.OutboxEventEntity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OutboxEventPublisher {
	
	@Autowired
	private KafkaTemplate<String,OrderEvent>kafkaTemplate;
	
	public void publish(OutboxEventEntity entity,String topic) {
		OrderEvent event = OrderEvent.newBuilder()
									 .setEventId(entity.getEventId())
									 .setOrderId(entity.getOrderId())
									 .setEventType(entity.getEventType())
									 .setDescription(entity.getDescription())
									 .setTimestamp(entity.getTimestamp().toString())
									 .setReplay(entity.isReplay())
									 .build();
		kafkaTemplate.send(topic,entity.getOrderId(), event);
	}
}