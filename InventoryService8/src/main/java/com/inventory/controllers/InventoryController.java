package com.inventory.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventory.model.PaymentProcessedEvent;
import com.inventory.services.InventoryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

	@Autowired
    private InventoryService inventoryService;

    /*
      Endpoint to process PaymentProcessedEvent
      Accepts the full PaymentProcessedEvent JSON in the request body
    */
    @PostMapping("/process-payment")
    public ResponseEntity<?> processPaymentEvent(@RequestBody PaymentProcessedEvent event) {

    	try {
	        // Process the payment event: check inventory, send events, save saga state
	    	String orderId = (String) event.getOrderId();
	    	String paymentId = (String) event.getPaymentId();
	    	Double amount = event.getAmount();
	        inventoryService.processPaymentEvent(orderId,paymentId,amount,event.getItems());
	        return ResponseEntity.ok("PaymentProcessedEvent processed for orderId: " + event.getOrderId());
    	}catch(IllegalArgumentException e) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Validation failed: " + e.getMessage());
    	}catch(Exception e) {
    		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing event: " + e);
    	}
	}
}