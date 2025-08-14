package com.kafka.BootCampProducer.config.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kafka.BootCampProducer.service.KafkaMessagePublisher;

@RestController
@RequestMapping("/sendMessage")
public class EventController {

	@Autowired
	private KafkaMessagePublisher kafkaMessagePublisher;
	
	@GetMapping("/{message}")
	public ResponseEntity<?> sendMessage(@PathVariable String message) {
		
		kafkaMessagePublisher.sendMessageToTopic(message);
		return ResponseEntity.status(200).body("The message: " + message + " published Successfully");	
		
		/*
			for(int i = 1;i < 20;i++) {
				kafkaMessagePublisher.sendMessageToTopic(message);
			}
		*/
	}
}
