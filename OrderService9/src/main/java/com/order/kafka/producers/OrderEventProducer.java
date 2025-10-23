package com.order.kafka.producers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.order.model.OrderCreatedEvent;
import com.order.model.OrderItem;
import com.order.postgres.model.Order;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderEventProducer {
	
	@Value("${app.kafka.topic.order-created}")
	private String topic;
	
	@Autowired
	private KafkaTemplate<String,Object>kafkaTemplate;
	
	public void sendOrderCreatedEvent(Order order) {
		  List<OrderItem> avroItems = order.getItems().stream()
	                .map(item -> OrderItem.newBuilder()
	                        .setProductId(item.getProductId())
	                        .setQuantity(item.getQuantity())
	                        .setPrice(item.getPrice())
	                        .build())
	                .collect(Collectors.toList());
		  OrderCreatedEvent event = OrderCreatedEvent.newBuilder()
				    .setOrderId(order.getOrderId())
				    .setCustomerId(order.getCustomerId())
				    .setEmail(order.getEmail())
				    .setTotalAmount(order.getTotalAmount())
				    .setItems(avroItems)
				    .setAddress(order.getAddress())
				    .setOrderDate(order.getOrderDate())  // now a String
				    .setTimestamp(System.currentTimeMillis())
				    .setStatus(order.getStatus())
				    .build();
		  kafkaTemplate.send(topic,order.getOrderId().toString(),event);
				  
	}
}