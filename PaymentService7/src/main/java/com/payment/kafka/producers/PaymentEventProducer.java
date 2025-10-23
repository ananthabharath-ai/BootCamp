package com.payment.kafka.producers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.payment.model.PaymentFailedEvent;
import com.payment.model.PaymentProcessedEvent;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PaymentEventProducer {

	@Autowired
	public KafkaTemplate<String,Object>kafkaTemplate;
	
	public void sendPaymentProcessedEvent(PaymentProcessedEvent event) {
		try {
			 log.info("Sending PaymentProcessedEvent for orderId: {}", event.getOrderId().toString());
			 kafkaTemplate.send("payment-processed-events",event.getOrderId().toString(),event);
		}catch (Exception e) {
			 log.error("Failed to send PaymentProcessedEvent for orderId: {}", event.getOrderId(), e);
		}
	}
	
	public void sendPaymentFailedEvent(PaymentFailedEvent event) {
		try {
			  log.info("Sending PaymentFailedEvent for orderId: {}", event.getOrderId());
			  kafkaTemplate.send("payment-failed-events",event.getOrderId().toString(), event);
		}catch(Exception e) {
			  log.error("Failed to send PaymentFailedEvent for orderId: {}", event.getOrderId(), e);
		}
	}
}	