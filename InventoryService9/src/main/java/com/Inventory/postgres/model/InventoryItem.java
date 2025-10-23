package com.Inventory.postgres.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory9_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {

	@Id
	@Column(name ="product_id")
	private String productId;
	
	@Column(name= "quantity")
	private int quantity;
}