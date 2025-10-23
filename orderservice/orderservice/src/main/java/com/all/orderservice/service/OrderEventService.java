package com.all.orderservice.service;

import com.all.orderservice.dto.OrderCreatedEvent;
import com.all.orderservice.dto.order;
import com.all.orderservice.mongo.OrderEventDocument;
import com.all.orderservice.mongo.OrderEventRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderEventService {

    private final OrderEventRepository repository;

    public OrderEventService(OrderEventRepository repository) {
        this.repository = repository;
    }

    public void saveEvent(OrderCreatedEvent event) {
        String orderId = event.getOrderId().toString();
        String custId = event.getCustomerId().toString();
        String date = event.getOrderDate().toString();
        Double totalAmount = event.getTotalAmount(); // Already a Double
        String address = event.getAddress().toString();
        String status = event.getStatus().toString();

        OrderEventDocument entity = new OrderEventDocument(orderId, custId, date, totalAmount, address, status);
        repository.save(entity);
        System.out.println("Saved to MongoDB: " + entity);
    }
}