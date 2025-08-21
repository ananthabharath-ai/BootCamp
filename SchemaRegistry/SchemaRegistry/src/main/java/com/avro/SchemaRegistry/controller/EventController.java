package com.avro.SchemaRegistry.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.avro.SchemaRegistry.dto.OrderEvent;
import com.avro.SchemaRegistry.producer.OrderCreatedEventProducer;

@RestController
public class EventController {
	
    @Autowired
    private OrderCreatedEventProducer orderProducer;
    
	 // New endpoint for OrderCreatedEvent
    @PostMapping("/events/order")
    public String sendOrderMessage(@RequestBody OrderEvent orderEvent) {
        orderProducer.send(orderEvent);
        return "OrderCreatedEvent message published";
    }
}