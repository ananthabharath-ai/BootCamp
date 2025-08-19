package com.avro.AvroSchemaRegistry.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.avro.AvroSchemaRegistry.dto.Employee;
import com.avro.AvroSchemaRegistry.dto.OrderCreatedEvent;
import com.avro.AvroSchemaRegistry.producer.KafkaAvroProducer;
import com.avro.AvroSchemaRegistry.producer.OrderCreatedEventProducer;

@RestController
public class EventController {
	
	@Autowired
	private KafkaAvroProducer producer;
	
    @Autowired
    private OrderCreatedEventProducer orderProducer;

    @PostMapping("/events")
	public String sendMessage(@RequestBody Employee employee) {
			producer.send(employee);
			return "message published";
	}
	
	 // New endpoint for OrderCreatedEvent
    @PostMapping("/events/order")
    public String sendOrderMessage(@RequestBody OrderCreatedEvent orderEvent) {
        orderProducer.send(orderEvent);
        return "OrderCreatedEvent message published";
    }
}