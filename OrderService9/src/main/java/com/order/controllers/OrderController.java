package com.order.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.postgres.model.Order;
import com.order.services.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {
	
	@Autowired
	private OrderService orderService;
	
	@PostMapping("/placeOrder")
	public ResponseEntity<?>createOrder(@RequestBody Order requestOrder){
		try {
			Order order = orderService.createOrder(requestOrder);
			return ResponseEntity.status(HttpStatus.OK).body(order);
		}catch(IllegalArgumentException ie) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Validation failed: " + ie.getMessage());
		}catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong : " +e.getMessage());
		}
	}
}