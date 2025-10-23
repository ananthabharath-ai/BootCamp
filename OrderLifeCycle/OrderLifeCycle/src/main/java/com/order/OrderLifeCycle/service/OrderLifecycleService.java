package com.order.OrderLifeCycle.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;

import com.order.OrderLifeCycle.model.EventType;
import com.order.OrderLifeCycle.model.OrderLifecycleDocument;
import com.order.OrderLifeCycle.model.OrderLifecycleDocument.Event;
import com.order.OrderLifeCycle.repository.OrderLifecycleRepository;

@Service
public class OrderLifecycleService {

    private final OrderLifecycleRepository repository;

    public OrderLifecycleService(OrderLifecycleRepository repository) {
        this.repository = repository;
    }

    public OrderLifecycleDocument addOrderPlaced(String orderId, Event event) {
        if (event.getType() != EventType.ORDER_PLACED) {
            throw new IllegalStateException("Only ORDER_PLACED can be added via POST.");
        }

        OrderLifecycleDocument document = repository.findByOrderId(orderId);

        if (document == null) {
            document = new OrderLifecycleDocument(orderId);
        } else if (hasEvent(document, EventType.ORDER_PLACED)) {
            throw new IllegalStateException("Order already placed.");
        }

        String timestamp = now();
        event.setTimestamp(timestamp);
        document.addEvent(event);
        return repository.save(document);
    }

    public OrderLifecycleDocument updateEvent(String orderId, Event event) {
        EventType type = event.getType();

        if (type == EventType.ORDER_PLACED) {
            throw new IllegalStateException("ORDER_PLACED must be added via POST, not PUT.");
        }

        OrderLifecycleDocument document = repository.findByOrderId(orderId);
        if (document == null) {
            throw new IllegalStateException("Order must be placed before updating events.");
        }

        if (type == EventType.ORDER_PAID) {
            if (!hasEvent(document, EventType.ORDER_PLACED)) {
                throw new IllegalStateException("Cannot pay before placing order.");
            }
            if (hasEvent(document, EventType.ORDER_PAID)) {
                throw new IllegalStateException("Order already paid.");
            }
        }

        if (type == EventType.ORDER_SHIPPED) {
            if (!hasEvent(document, EventType.ORDER_PAID)) {
                throw new IllegalStateException("Cannot ship before payment.");
            }
            if (hasEvent(document, EventType.ORDER_SHIPPED)) {
                throw new IllegalStateException("Order already shipped.");
            }
        }

        event.setTimestamp(now());
        document.addEvent(event);
        return repository.save(document);
    }

    public OrderLifecycleDocument getByOrderId(String orderId) {
        return repository.findByOrderId(orderId);
    }

    public List<OrderLifecycleDocument> getAllOrders() {
        return repository.findAll();
    }

    public boolean deleteOrder(String orderId) {
        OrderLifecycleDocument doc = repository.findByOrderId(orderId);
        if (doc != null) {
            repository.delete(doc);
            return true;
        }
        return false;
    }

    public OrderLifecycleDocument deleteEvent(String orderId, EventType eventType) {
        OrderLifecycleDocument doc = repository.findByOrderId(orderId);
        if (doc == null) {
            throw new IllegalStateException("Order not found.");
        }

        switch (eventType) {
            case ORDER_PLACED:
                // Deleting ORDER_PLACED removes the whole order
                repository.delete(doc);
                return null; // or return an empty doc if preferred

            case ORDER_PAID:
                // Delete ORDER_PAID and dependent ORDER_SHIPPED
                boolean removedPaid = doc.getEvents().removeIf(e ->
                        e.getType() == EventType.ORDER_PAID || e.getType() == EventType.ORDER_SHIPPED);
                if (!removedPaid) {
                    throw new IllegalStateException("ORDER_PAID not found in this order.");
                }
                break;

            case ORDER_SHIPPED:
                // Delete only ORDER_SHIPPED
                boolean removedShipped = doc.getEvents().removeIf(e -> e.getType() == EventType.ORDER_SHIPPED);
                if (!removedShipped) {
                    throw new IllegalStateException("ORDER_SHIPPED not found in this order.");
                }
                break;

            default:
                throw new IllegalStateException("Invalid event type.");
        }

        return repository.save(doc);
    }


    private boolean hasEvent(OrderLifecycleDocument doc, EventType type) {
        return doc.getEvents().stream().anyMatch(e -> e.getType() == type);
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    }
}