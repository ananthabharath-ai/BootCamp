package com.Inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InventoryService9Application {

	public static void main(String[] args) {
		SpringApplication.run(InventoryService9Application.class, args);
	}
}