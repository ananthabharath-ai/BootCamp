package com.springboot.first.SpringBootKickoff.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springboot.first.SpringBootKickoff.model.User;
import com.springboot.first.SpringBootKickoff.services.UserService;

@RestController
@RequestMapping("/users")
public class UserController {
	
	@Autowired
	private UserService userService;
	
    @PostMapping("/add")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        return userService.createUser(user);
    }
    
    @GetMapping("/allusers")
    public ResponseEntity<?>getallusers(){
    	return userService.getAllUsers();
    }
	
	@GetMapping("byId/{id}")
	public ResponseEntity<?>getUserById(@PathVariable Long id){
		return userService.getByUserId(id);
	}
	
	@GetMapping("byEmail/{email}")
	public ResponseEntity<?>getUserById(@PathVariable String email){
		return userService.getByEmail(email);
	}
	
	@GetMapping("byPhoneNumber/{phoneNumber}")
	public ResponseEntity<?>getUserByPhoneNumber(@PathVariable String phoneNumber){
		return userService.getByPhoneNumber(phoneNumber);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?>deleteUser(@PathVariable Long id){
		return userService.deleteByUserId(id);
	}
}