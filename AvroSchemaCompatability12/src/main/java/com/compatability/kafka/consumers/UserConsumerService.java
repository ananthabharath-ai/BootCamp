package com.compatability.kafka.consumers;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.compatability.model.User1;

@Service
public class UserConsumerService {

    @KafkaListener(
        topics = "${app.kafka.topic.schema-compatabilty}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeUser(User1 user) {
        // No manual alias or null handling needed
        System.out.println("Consumed User → id: " + user.getId() +
                ", name: " + user.getName() +
                ", email: " + user.getEmail() +
                ", phone: " + (user.getPhone() != null ? user.getPhone() : "N/A"));
    }
}