package com.payment.kafka.producers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.payment.model.PaymentCompletedEvent;
import com.payment.model.PaymentFailedEvent;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentProducer {
	
	@Autowired
	KafkaTemplate<String,Object>kafkaTemplate;
	
	@Value("${app.kafka.topic.payment-processed}")
	private String paymentSucess;
	
	@Value("${app.kafka.topic.payment-failed}")
	private String paymentFailed;
	
	public void sendPaymentCompleted(PaymentCompletedEvent event) {
		kafkaTemplate.send(paymentSucess,String.valueOf(event.getOrderId()), event);
	}
	
	public void sendPaymentFailed(PaymentFailedEvent event) {
		kafkaTemplate.send(paymentFailed,String.valueOf(event.getOrderId()),event);
	}
}

/*
 * topics defined in the application.properties
app.kafka.topic.payment-processed=payment-processed9
app.kafka.topic.payment-failed=payment-failed9
*/