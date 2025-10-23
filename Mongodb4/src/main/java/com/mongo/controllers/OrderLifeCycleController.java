package com.mongo.controllers;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mongo.model.OrderLifecycleDocument;
import com.mongo.services.OrderLifecycleService;

@RestController
@RequestMapping("/orders")
public class OrderLifeCycleController {
	
	@Autowired
	private OrderLifecycleService orderService;

	//1. place the order
	@PostMapping("/place")
	public ResponseEntity<OrderLifecycleDocument>placeOrder(){
		OrderLifecycleDocument newOrder = orderService.placeOrder();
		return new ResponseEntity<OrderLifecycleDocument>(newOrder,HttpStatus.CREATED);
	}
	
	// 2. Add paid event to an order
	@PostMapping("/pay/{orderId}")
	public ResponseEntity<?>payOrder(@PathVariable String orderId){
		Object result = orderService.payOrder(orderId);
		if(result instanceof OrderLifecycleDocument) {
			return ResponseEntity.status(HttpStatus.CREATED).body(result);
		}else if(result instanceof String message){
			if(message.startsWith("order not found")) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
			}else {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
			}
		}else {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error");
		}
	}
	
	//3. Add shipped event to the order
	@PostMapping("/ship/{orderId}")
	public ResponseEntity<?>shipOrder(@PathVariable String orderId){
		Object result = orderService.shipOrder(orderId);
		if(result instanceof OrderLifecycleDocument) {
			return ResponseEntity.status(HttpStatus.CREATED).body(result);
		}
		else if(result instanceof String message) {
			if(message.startsWith("order not found")) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
			}
			else if(message.contains("paid")) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
			}else {
				return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
			}
		}
		else {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error");
		}
	}
	
	//4. get the orderLifeCycle
	@GetMapping("byOrderID/{orderId}")
	public ResponseEntity<?>getTheOrderLifeCycle(@PathVariable String orderId){
		Optional<OrderLifecycleDocument>order = orderService.getOrderLifeCycle(orderId);
		if(order.isPresent()) {
			return ResponseEntity.status(HttpStatus.FOUND).body(order.get());
		}else {
			String message = String.format("No orders found with the given orderId %s",orderId);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);
		}
	}
}