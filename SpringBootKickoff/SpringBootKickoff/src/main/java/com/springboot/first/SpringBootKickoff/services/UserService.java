package com.springboot.first.SpringBootKickoff.services;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.springboot.first.SpringBootKickoff.model.User;
import com.springboot.first.SpringBootKickoff.repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	//create Use
    private static final String EMAIL_REGEX = "^[A-Za-z][A-Za-z0-9._%+-]*@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_REGEX = "^[6-9]\\d{9}$";
    
    // Helper validation methods
    private boolean isValidEmail(String email) {
        return Pattern.matches(EMAIL_REGEX, email);
    }

    private boolean isValidPhone(String phone) {
        return Pattern.matches(PHONE_REGEX, phone);
    }
    
    //create User
    public ResponseEntity<?> createUser(User user) {
        if (user.getId() == null || user.getId().equals("")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User ID is null and should be manually entered");
        }
        if (user.getName() == null || user.getName().equals("")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User Name is null and should be manually entered");
        }
        if (userRepository.existsById(user.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("User ID already exists");
        }
        if (!isValidEmail(user.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid email format");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already registered");
        }
        if (!isValidPhone(user.getPhoneNumber())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid phone number format and it should start with 6-9 and should be of 10digits");
        }
        if (userRepository.findByPhoneNumber(user.getPhoneNumber()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Phone number already exists");
        }

        User savedUser = userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }
    
    //get all users
    public ResponseEntity<?>getAllUsers(){
    	List<User>users = userRepository.findAll();
    	if(users.isEmpty()) {
    		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No users exists");
    	}else
    	{
    		return ResponseEntity.status(HttpStatus.OK).body(users);
    	}
    }
	
    
	//get by userId
	public ResponseEntity<?>getByUserId(Long id){
		Optional<User>user = userRepository.findById(id);
		if(user.isPresent()) {
			return ResponseEntity.ok(user.get());
		}else
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("user not found with userId: " + id);
		}
	}
	
	//get by phoneNumber
	public ResponseEntity<?>getByPhoneNumber(String phoneNumber){
		Optional<User>user = userRepository.findByPhoneNumber(phoneNumber);
		if(user.isPresent()) {
			return ResponseEntity.ok(user.get());
		}else
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("user not found with phoneNumber: " + phoneNumber);
		}
	}
	
	//get by email Id
	public ResponseEntity<?>getByEmail(String email){
		Optional<User>user = userRepository.findByEmail(email);
		if(user.isPresent()) {
			return ResponseEntity.ok(user.get());
		}else
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("user not found with email: " + email);
		}
	}
	
	//delete by id
	public ResponseEntity<?> deleteByUserId(Long id) {
		Optional<User>user = userRepository.findById(id);
		if(user.isPresent()) {
			userRepository.deleteById(id);
			 return ResponseEntity.ok("User deleted successfully with ID: " + id);
		}else
		{
			 return ResponseEntity.status(HttpStatus.NOT_FOUND)
                     .body("User not found with ID: " + id);
		}
	}
}