package com.all.orderservice.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.all.orderservice.dto.OrderCreatedEvent;
import com.all.orderservice.dto.order;
import com.all.orderservice.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @Value("${app.kafka.topic.order-created}")
    private String topic;

    public OrderService(OrderRepository repository, KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }
    
    //1. create the order and save it in the postgres
    public String createOrder(OrderCreatedEvent event) {

        String orderId = (String) event.getOrderId();
        String custId = (String)event.getCustomerId();
        String date = (String)event.getOrderDate();
        Double totalAmount = event.getTotalAmount();
        String address = (String)event.getAddress();
        String status = (String)event.getStatus();

        // 1️. Validate required fields
        if (orderId == null || orderId.isEmpty()) {
            return "orderId cannot be null or empty";
        }
        if (custId == null || custId.isEmpty()) {
            return "customerId cannot be null or empty";
        }
        if (date == null || date.isEmpty()) {
            return "orderDate cannot be null or empty";
        }
        if(totalAmount <= 0) {
        	return "The totalAmount cannot less than or eqaul to zero";
        }
        if (address == null || address.isEmpty()) {
            return "address cannot be null or empty";
        }
        if (status == null || status.isEmpty()) {
            return "status cannot be null or empty";
        }
        if (!"CREATED".equalsIgnoreCase(status)) {
            return "status can be only 'CREATED' when creating a new order";
        }

        // 2️. Check for duplicate orderId
        if (repository.existsById(orderId)) {
            return "Duplicate orderId: " + orderId;
        }

        // 3️. Save to PostgreSQL
        order entity = new order(orderId, custId, date, totalAmount, address, status);
        repository.save(entity);

        // 4️. Send to Kafka
        try {
            kafkaTemplate.send(topic, event).get();
        } catch (Exception e) {
            return "Order saved but failed to send to Kafka: " + e.getMessage();
        }

        return "Order created successfully with orderId: " + orderId;
    }
    
    //2. get all the orders
    public List<order> getAllOrders() {
        return repository.findAll();
    }
    
    //3. Get order by ID
    public Optional<order> getOrderById(String orderId) {
        return repository.findById(orderId);
    }

    //4. Delete order by ID
    public boolean deleteOrderById(String orderId) {
        if (repository.existsById(orderId)) {
            repository.deleteById(orderId);
            return true;
        }
        return false;
    }
}