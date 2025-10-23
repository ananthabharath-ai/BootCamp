package com.outbox.services;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.outbox.kafka.producer.OutboxEventPublisher;
import com.outbox.postgres.model.OutboxEventEntity;
import com.outbox.postgres.repositories.OutboxEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReplayEngineService {

	@Value("${app.kafka.topic.outbox-pattern}")
	private String topic;
	
	@Autowired
	private OutboxEventRepository repo;
	
	@Autowired
	private OutboxEventPublisher publisher;
	
	@Scheduled(fixedDelay = 30000)
	@Transactional
	public void replayUnsentEvents() {
		List<OutboxEventEntity>events = repo.findByReplayFalse();
		
		if(events.isEmpty()) {
			log.info("No unsent events to replay");
			return;
		}
		
		for(OutboxEventEntity event : events) {
			try {
				publisher.publish(event, topic);
				event.setReplay(true);
				repo.save(event);
                log.info("Replayed event: {}", event.getEventId());
			}catch(Exception e) {
				 log.error("Failed to replay event {}: {}", event.getEventId(), e.getMessage());
			}
		}
	}
}