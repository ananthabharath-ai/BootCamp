package com.compatability.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.compatability.kafka.producers.UserProducerService;
import com.compatability.model.User1;


@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserProducerService userProducerService;

    @PostMapping
    public ResponseEntity<?> sendUser(@RequestBody User1 user) {
    	try {
    		userProducerService.sendUser(user);
    		return ResponseEntity.status(HttpStatus.OK).body("User sent successfully with userId : " + user.getId());
    	}catch (IllegalArgumentException ie) {
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("there is some error in the request: " + ie.getMessage());
    	}catch(Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error: " + e.getMessage());
		}
    }
}