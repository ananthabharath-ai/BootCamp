package com.order.OrderLifeCycle;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EndPointTest {
	
	@GetMapping("/hello")
	public String hello() {
		return "Hello";
	}
}