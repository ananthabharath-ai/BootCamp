package com.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry  // Enable Spring's retry capabilities
public class PaymentService9Application {
	public static void main(String[] args) {
		SpringApplication.run(PaymentService9Application.class, args);
	}
}