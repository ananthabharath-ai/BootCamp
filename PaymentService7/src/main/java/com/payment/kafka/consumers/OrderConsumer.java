package com.payment.kafka.consumers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.payment.model.OrderCreatedEvent;
import com.payment.services.PaymentService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OrderConsumer {
	
	@Autowired
	private PaymentService paymentService;
	
	@KafkaListener(topics = "${app.kafka.topic.order-created}",groupId = "payment-group")
	public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
		  log.info("Received OrderCreatedEvent for orderId: {}", event.getOrderId());
		  try {
			  paymentService.processPayment(event);
		  }
		  catch (Exception e) {
	            log.error("Error processing payment for orderId: {}. Error: {}", event.getOrderId(), e.getMessage());
	            // Error is logged. The retry logic in PaymentService will handle transient failures.
	        }
	}
}