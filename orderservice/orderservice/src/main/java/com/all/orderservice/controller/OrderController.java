package com.all.orderservice.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.all.orderservice.dto.OrderCreatedEvent;
import com.all.orderservice.dto.order;
import com.all.orderservice.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    // 1️. Create a new order
    @PostMapping
    public ResponseEntity<String> createOrder(@RequestBody OrderCreatedEvent event) {
        String message = service.createOrder(event);

        // Determine status code based on message
        if (message.contains("cannot be null") || message.contains("status can be only") || message.contains("The totalAmount")) {
            return ResponseEntity.badRequest().body(message); // 400
        } else if (message.startsWith("Duplicate orderId")) {
            return ResponseEntity.status(409).body(message); // 409 Conflict
        } else if (message.startsWith("Order saved but failed to send to Kafka")) {
            return ResponseEntity.status(500).body(message); // 500 Internal Server Error
        } else {
            return ResponseEntity.status(201).body(message); // 201 Created
        }
    }

    // 2️. Get all orders
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        List<order> orders = service.getAllOrders();
        if (orders.isEmpty()) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "No orders present");
            return ResponseEntity.status(200).body(response); // 200 OK with message
        }
        return ResponseEntity.ok(orders); // 200 OK with list
    }

    // 3️. Get order by orderId
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable String orderId) {
        Optional<order> foundOrder = service.getOrderById(orderId);
        if (foundOrder.isPresent()) {
            return ResponseEntity.ok(foundOrder.get());
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Order with ID '" + orderId + "' not found");
            return ResponseEntity.status(404).body(response);
        }
    }

    // 4️. Delete order by orderId
    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> deleteOrderById(@PathVariable String orderId) {
        boolean deleted = service.deleteOrderById(orderId);
        if (deleted) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Order with ID '" + orderId + "' deleted successfully");
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Order with ID '" + orderId + "' not found");
            return ResponseEntity.status(404).body(response);
        }
    }
}