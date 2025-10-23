package com.outbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EventReplay13Application {
	public static void main(String[] args) {
		SpringApplication.run(EventReplay13Application.class, args);
	}
}