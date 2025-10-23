package com.order.OrderLifeCycle.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "order_lifecycle")
public class OrderLifecycleDocument {

    @Id
    private String id;
    private String orderId;
    private List<Event> events = new ArrayList<>();

    public OrderLifecycleDocument() {}

    public OrderLifecycleDocument(String orderId) {
        this.orderId = orderId;
    }

    public String getId() { return id; }
    public String getOrderId() { return orderId; }
    public List<Event> getEvents() { return events; }

    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setEvents(List<Event> events) { this.events = events; }

    public void addEvent(Event event) {
        this.events.add(event);
    }

    public static class Event {
        private EventType type;
        private String timestamp;
        private String details;

        public Event() {}

        public Event(EventType type, String details) {
            this.type = type;
            this.details = details;
        }

        public EventType getType() { return type; }
        public String getTimestamp() { return timestamp; }
        public String getDetails() { return details; }

        public void setType(EventType type) { this.type = type; }
        public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
        public void setDetails(String details) { this.details = details; }
    }
}