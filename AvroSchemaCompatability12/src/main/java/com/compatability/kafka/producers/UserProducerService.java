package com.compatability.kafka.producers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.compatability.model.User1;

@Service
public class UserProducerService {

    @Value("${app.kafka.topic.schema-compatabilty}")
    private String schemaTopic;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendUser(User1 user) {
    	
        int id = user.getId();
        String name  = (String)user.getName();
        String email = (String)user.getEmail();
        
        if (id <= 0) {
        	throw new IllegalArgumentException("Id must be greater than zero");
        }
        if (name == null || name.isBlank()) {
        	throw new IllegalArgumentException("Name cannot be null or empty");
        }
        if (email == null || email.isBlank()) {
        	throw new IllegalArgumentException("Email cannot be null or empty");
        }

        String pattern = "^[a-zA-Z][A-Za-z0-9_%+-]+@[a-zA-Z]+\\.[a-zA-Z]{2,6}$";
        if (!email.matches(pattern)) {
        	throw new IllegalArgumentException("Email format is wrong");
        }
        User1 user1 = User1.newBuilder()
                     .setId(id)
                     .setName(name)
                     .setEmail(email)
                     .setPhone(user.getPhone() != null ? user.getPhone().toString() : null)
                     .build();
        kafkaTemplate.send(schemaTopic, String.valueOf(id), user1);
        System.out.println("Sent User: " + user1);
    }
}