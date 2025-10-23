package com.Shipping.kafka.producers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.Shipping.model.ShipmentCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class ShippingProducer {
	
	@Autowired
	private KafkaTemplate<String,Object>kafkaTemplate;
	
	@Value("${app.kafka.topic.shipping-scheduled}")
	private String shippingTopic;
	
	public void ShippingScheduledEvent(ShipmentCreatedEvent event) {
		kafkaTemplate.send(shippingTopic,String.valueOf(event.getOrderId()), event);
		log.info("Sent ShippingScheduledEvent for order {}", event.getOrderId());
	}
}

/*
#outgoing events
app.kafka.topic.shipping-scheduled=shipping-scheduled9
*/