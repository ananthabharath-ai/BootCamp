package com.mongo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EndPointTest {
	
	@GetMapping("/hello")
	public String sayHello() {
		return "hello";
	}
}