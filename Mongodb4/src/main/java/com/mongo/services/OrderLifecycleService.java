package com.mongo.services;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mongo.model.OrderEvent;
import com.mongo.model.OrderLifecycleDocument;
import com.mongo.repositories.OrderLifeCycleRepository;

@Service
public class OrderLifecycleService {

	@Autowired
	private OrderLifeCycleRepository repo;
	
	/*
	1. Place Order 
	   Create a new OrderLifecycleDocument with a unique, generated order ID using the uuid.
	   and record the 'orderPlaced' event.
	   Logic: Create document, add 'orderPlaced' event details, save to DB.
	*/
	public OrderLifecycleDocument placeOrder() {
		String generatedOrderId = UUID.randomUUID().toString();
		OrderLifecycleDocument document = new OrderLifecycleDocument(generatedOrderId);
		String orderDetails = String.format("order %s has been placed successfully",generatedOrderId);
		document.getEvents().add(new OrderEvent("orderPlaced",LocalDateTime.now(),orderDetails));
		
		//save to mongodb
		repo.save(document);
		return document;
	}
	
	//2. Paid Order Adds an 'orderPaid' event only if the order has been previously placed and if it is not paid before
	public Object payOrder(String orderId) {
		
		Optional<OrderLifecycleDocument>optionalOrder = repo.findByOrderId(orderId);
		
		//1. check if order is present or not
		if(optionalOrder.isEmpty()) {
			return "order not found with orderId : " + orderId;
		}
		
		//2. check if the order has been placed
		OrderLifecycleDocument order = optionalOrder.get();
		boolean isPlaced = order.getEvents().stream().anyMatch(e -> "orderPlaced".equalsIgnoreCase(e.getEventName()));
		if(!isPlaced) {
			String placed = String.format("Order with orderId %s has not been placed yet", orderId);
			return placed;
		}
		
		//3. checking if the order has been paid before
		boolean isPaid = order.getEvents().stream().anyMatch(e -> "orderPaid".equalsIgnoreCase(e.getEventName()));
		if(isPaid) {
			String paid = String.format("order with orderId %s has been already paid",orderId);
			return paid;
		}
		
		//4. add the orderPaid event
		String message = String.format("order %s has been paid successfully",orderId);
		OrderEvent paidEvent = new OrderEvent("orderPaid",LocalDateTime.now(), message);
		order.getEvents().add(paidEvent);
		
		//5. save to the mongodb database and return order
		repo.save(order);
		return order;
	}
		
	// 3. Ship Order: Adds 'orderShipped' event only if order is placed and paid
	public Object shipOrder(String orderId) {
		
		Optional<OrderLifecycleDocument>optionalOrder = repo.findByOrderId(orderId);
		
		//1. check if the order is present or not
		if(optionalOrder.isEmpty()) {
			return "order not found with orderId : " + orderId;
		}
		
		//2. check if the order has been placed or not
		OrderLifecycleDocument order = optionalOrder.get();
		boolean isPlaced = order.getEvents().stream().anyMatch(e -> "orderPlaced".equalsIgnoreCase(e.getEventName()));
		if(!isPlaced) {
			String placedMessage = String.format("order with orderId : %s has not been placed yet",orderId);
			return placedMessage;
		}
		
		//3. check if the order has been paid or not
		boolean isPaid = order.getEvents().stream().anyMatch(e -> "orderPaid".equalsIgnoreCase(e.getEventName()));	
		if(!isPaid) {
			String paidMesssage = String.format("order with orderId : %s has not been paid yet",orderId);
			return paidMesssage;
		}
		
		//4. check if the order has been shipped
		boolean isShipped = order.getEvents().stream().anyMatch(e -> "orderShipped".equalsIgnoreCase(e.getEventName()));
		if(isShipped) {
			String shippedMessage = String.format("order with orderId : %s has already been shipped",orderId);
			return shippedMessage;
		}
		
		//5. add the shippedEvent
		String message =  String.format("order %s has been shipped successfully",orderId);
		OrderEvent shippedEvent = new OrderEvent("orderShipped",LocalDateTime.now(),message);
		order.getEvents().add(shippedEvent);
		
		//6. save the shipped event to the db and return the order
		repo.save(order);
		return order;
	}
	
	//4.  Retrieves the full lifecycle document for an order.
	public Optional<OrderLifecycleDocument>getOrderLifeCycle(String orderId){
		return repo.findByOrderId(orderId);
	}
}