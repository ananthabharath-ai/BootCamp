package com.retry.EventHandling.controller;

import com.retry.EventHandling.dto.OrderCreatedEvent;
import com.retry.EventHandling.dto.OrderCreatedEvents;
import com.retry.EventHandling.kafka.producer.OrderEventProducerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/trigger")
public class OrderEventController {

    private final OrderEventProducerService orderEventProducer;

    public OrderEventController(OrderEventProducerService orderEventProducer) {
        this.orderEventProducer = orderEventProducer;
    }

    // This is your new API endpoint
    @PostMapping("/order")
    public ResponseEntity<Map<String, String>> triggerOrderProcessing(@RequestBody OrderCreatedEvents request) {
        // Convert the incoming request into the Avro format
        OrderCreatedEvent event = OrderCreatedEvent.newBuilder()
                .setOrderId(request.getOrderId())
                .setCustomerId(request.getCustomerId())
                .setOrderDate(request.getOrderDate())
                .setTotalAmount(request.getTotalAmount())
                .setAddress(request.getAddress())
                .setStatus(request.getStatus())
                .build();

        // Send the event to Kafka for this application's own consumer to pick up
        orderEventProducer.sendOrderEvent(event);

        Map<String, String> response = Map.of(
            "message", "Order event was produced to Kafka for processing.",
            "orderId", event.getOrderId().toString()
        );

        return new ResponseEntity<>(response, HttpStatus.ACCEPTED);
    }
}