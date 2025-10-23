package com.outbox.controllers;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.outbox.kafka.producer.OutboxEventPublisher;
import com.outbox.postgres.model.OutboxEventEntity;
import com.outbox.postgres.repositories.OutboxEventRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/outbox/orders")
@RequiredArgsConstructor
public class OrderEventController {

	@Value("${app.kafka.topic.outbox-pattern}")
	private String topic;

	@Autowired
	private OutboxEventRepository repo;
	
	@Autowired
	private OutboxEventPublisher publisher;
	
	@PostMapping
	public OutboxEventEntity createOrderEvent(@RequestBody OutboxEventEntity request) {
		request.setTimestamp(Instant.now());
		request.setReplay(false);
		OutboxEventEntity event = repo.save(request);
		publisher.publish(event, topic);
		return event;
	}
	
	@GetMapping("/all")
	public ResponseEntity<?>getAll(){
		List<OutboxEventEntity>orders = repo.findAll();
		if(orders.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No orders found in the database");
		}else
		{
			return ResponseEntity.status(HttpStatus.OK).body(orders);
		}
	}
	
	@GetMapping("/byEventId/{id}")
	public ResponseEntity<?>getByEventId(@PathVariable String id){
		Optional<OutboxEventEntity>order = repo.findById(id);
		if(order.isPresent()) {
			return ResponseEntity.status(HttpStatus.OK).body(order.get());
		}else {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No orders found with the orderId " + id);
		}
	}
}