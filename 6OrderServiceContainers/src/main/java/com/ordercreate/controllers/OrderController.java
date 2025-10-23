package com.ordercreate.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ordercreate.model.Order;
import com.ordercreate.model.OrderEvent;
import com.ordercreate.services.OrderService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/order")
@Slf4j
public class OrderController {
	
	private final OrderService orderService;
	
	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}
	
	@PostMapping
	public ResponseEntity<?>createOrder(@RequestBody Order order){
		try {
			OrderEvent createdOrder = orderService.createOrder(order);
			return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
		}
		catch(IllegalArgumentException ie) {
			log.error("Bad request for createOrder : {}",ie.getMessage());
			Map<String,String>errorResponse = Map.of(
					"status", "400",
	                "error", "Bad Request",
	                "message",ie.getMessage()
					);
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
		}
		catch(Exception e) {
            log.error("Internal Server Error during createOrder", e);
             Map<String, String> errorResponse = Map.of(
                "status", "500",
                "error", "Internal Server Error",
                "message", "An unexpected error occurred. Please try again later."
            );
 			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
		}
	}
}