package com.order.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.order.kafka.producers.OrderEventProducer;
import com.order.mongo.model.OrderSaga;
import com.order.mongo.repositories.OrderSagaRepository;
import com.order.postgres.model.Order;
import com.order.postgres.repositories.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
	
	@Autowired
	private OrderRepository orderRepo;
	
	@Autowired
	private OrderSagaRepository orderSagaRepo;
	
	@Autowired
	private OrderEventProducer producer;
	
	public Order createOrder(Order order) {
		
		//1. check if the order is present or not
		if(order == null) {
			throw new IllegalArgumentException("Order cannot be empty");
		}
		
		//2. Customer ID cannot be null or empty
		if(order.getCustomerId() == null || order.getCustomerId().isBlank()) {
			throw new IllegalArgumentException("Customer id cannot be null or empty");
		}
		
		//3. Email cannot be null or empty
		if(order.getEmail() == null || order.getEmail().isBlank()) {
		    throw new IllegalArgumentException("Email cannot be null or empty");
		}

		//4. Email pattern
		String emailRegex = "^[A-Za-z][A-Za-z0-9._%+-]*@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
		Pattern pattern = Pattern.compile(emailRegex);
		if(!pattern.matcher(order.getEmail()).matches()) {
		    throw new IllegalArgumentException("Email format is invalid");
		}
		
		//5. Address cannot be null or empty
		if(order.getAddress() == null || order.getAddress().isBlank()) {
			throw new IllegalArgumentException("Address cannot be null or empty");
		}
				
		order.setStatus("Created");
		double totalAmount = order.getItems().stream()
				.mapToDouble(item -> item.getPrice() * item.getQuantity())
				.sum();
		
		//4. checking if the total amount is greater than 0 or not
		if(totalAmount <= 0){
			throw new IllegalArgumentException("total amount is not greater than 0 so it is invalid order");
		}
		
		order.setTotalAmount(totalAmount);
		order.setOrderDate(LocalDateTime.now().toString());  // "2025-10-09T14:30:00"
		Order savedOrder = orderRepo.save(order);
		OrderSaga saga = OrderSaga.builder()
		        .orderId(savedOrder.getOrderId())
		        .status("ORDER_CREATED")
		        .lastUpdated(Instant.now())
		        .build();

		orderSagaRepo.save(saga);
		producer.sendOrderCreatedEvent(savedOrder);
		return savedOrder;
	}
}