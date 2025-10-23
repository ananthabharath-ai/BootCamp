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
	
    /**
     * Flow 1: Creates a new order.
     * Saves to DB, publishes event with replayId: null
     */
	@PostMapping("/placeOrder")
	public ResponseEntity<?> createOrder(@RequestBody Order requestOrder){
		try {
            // This is a new order, so it must not have an orderId
            if (requestOrder.getOrderId() != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("A new order must not have an 'orderId'");
            }
			Order order = orderService.createOrder(requestOrder);
			return ResponseEntity.status(HttpStatus.OK).body(order);
		}catch(IllegalArgumentException ie) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Validation failed: " + ie.getMessage());
		}catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong : " +e.getMessage());
		}
	}

    /**
     * Flow 2: Replays an order event.
     * Does NOT save to DB, publishes event with replayId: "string"
     * Requires 'orderId' and 'items' in the body.
     */
    @PostMapping("/replay")
	public ResponseEntity<?> replayOrder(@RequestBody Order requestOrder){
		try {
            // This is a replay, so it MUST have an orderId
            if (requestOrder.getOrderId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("A replay request must include the 'orderId'");
            }
            // We pass the full request body to the service
			Order order = orderService.replayOrder(requestOrder);
			return ResponseEntity.status(HttpStatus.OK).body(order);
		}catch(IllegalArgumentException ie) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Validation failed: " + ie.getMessage());
		}catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong : " +e.getMessage());
		}
	}
}