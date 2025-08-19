package com.avro.AvroSchemaRegistry.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.avro.AvroSchemaRegistry.dto.Employee;
import com.avro.AvroSchemaRegistry.producer.KafkaAvroProducer;

@RestController
public class EventController {
	
	@Autowired
	private KafkaAvroProducer producer;
	
	@PostMapping("/events")
	public String sendMessage(@RequestBody Employee employee) {
			producer.send(employee);
			return "message published";
	}
}