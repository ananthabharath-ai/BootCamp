package com.payment.kafka.consumers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.order.model.OrderCreatedEvent;
import com.payment.services.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentConsumer {
	
	@Autowired
	private PaymentService paymentService;
	
	@KafkaListener(topics = "${app.kafka.topic.order-created}",groupId ="${spring.kafka.consumer.group-id}")
	public void consume(OrderCreatedEvent order) {
		log.info("Received OrderCreatedEvent for order {}", order.getOrderId());
		try {
			paymentService.processPayment(order);
		}catch(Exception e) {
		     log.error("Payment processing error for order {}: {}", order.getOrderId(), e.getMessage());
		}
	}
}

//spring.kafka.consumer.group-id=payment-service-group9 -> consumer groupid for payment
//app.kafka.topic.order-created=order-created9 ->orderCreatedEvent producer