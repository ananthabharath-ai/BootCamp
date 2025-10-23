package com.retry.EventHandling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry // Enable Spring's Retry capabilities
public class EventHandlingApplication {
	public static void main(String[] args) {
		SpringApplication.run(EventHandlingApplication.class, args);
	}
}