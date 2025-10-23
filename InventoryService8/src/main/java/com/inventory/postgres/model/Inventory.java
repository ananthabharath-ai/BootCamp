package com.inventory.postgres.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "\"Inventorysaga8\"") // Quotes ensure exact case match in PostgreSQL
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @Column(name = "product_id") // map to exact column name in the db
    private String productId;

    @Column(name = "quantity_available")
    private Integer quantity;
}