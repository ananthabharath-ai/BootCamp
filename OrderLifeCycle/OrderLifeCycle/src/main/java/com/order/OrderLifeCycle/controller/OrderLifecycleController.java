package com.order.OrderLifeCycle.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.order.OrderLifeCycle.model.EventType;
import com.order.OrderLifeCycle.model.OrderLifecycleDocument;
import com.order.OrderLifeCycle.model.OrderLifecycleDocument.Event;
import com.order.OrderLifeCycle.service.OrderLifecycleService;

@RestController
@RequestMapping("/order-events")
public class OrderLifecycleController {

    private final OrderLifecycleService service;

    public OrderLifecycleController(OrderLifecycleService service) {
        this.service = service;
    }

    @PostMapping("/{orderId}/add")
    public ResponseEntity<?> addOrderPlaced(@PathVariable String orderId, @RequestBody Event event) {
        try {
            OrderLifecycleDocument updated = service.addOrderPlaced(orderId, event);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Event rejected", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Error", e.getMessage()));
        }
    }

    @PutMapping("/{orderId}/update")
    public ResponseEntity<?> updateEvent(@PathVariable String orderId, @RequestBody Event event) {
        try {
            OrderLifecycleDocument updated = service.updateEvent(orderId, event);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Event rejected", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Error", e.getMessage()));
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable String orderId) {
        OrderLifecycleDocument doc = service.getByOrderId(orderId);
        if (doc == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Order ID not found"));
        }
        return ResponseEntity.ok(doc);
    }

    @GetMapping
    public ResponseEntity<?> getAllOrders() {
    	List<OrderLifecycleDocument>orders = service.getAllOrders();
    	if(orders .isEmpty()) {
    		return ResponseEntity.ok("No orders found");
    	}
    	return ResponseEntity.ok(orders);
    
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> deleteOrder(@PathVariable String orderId) {
        boolean deleted = service.deleteOrder(orderId);
        if (deleted) {
            return ResponseEntity.ok("Order is deleted with orderid: "+ orderId);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Order ID not found"));
        }
    }

    @DeleteMapping("/{orderId}/event/{eventType}")
    public ResponseEntity<?> deleteEvent(@PathVariable String orderId, @PathVariable EventType eventType) {
        try {
            OrderLifecycleDocument updated = service.deleteEvent(orderId, eventType);
            if (updated == null) {
                //return ResponseEntity.noContent().build(); // order deleted
            	return ResponseEntity.ok("order is deleted as the order placed event is deleted with id: "+orderId);
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", e.getMessage()));
        }
    }

    // Error response class
    static class ErrorResponse {
        private String error;
        private String message;

        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
        }

        public String getError() { return error; }
        public String getMessage() { return message; }
    }
}
