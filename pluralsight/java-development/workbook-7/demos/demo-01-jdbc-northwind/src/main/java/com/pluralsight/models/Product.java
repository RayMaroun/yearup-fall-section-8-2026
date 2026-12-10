package com.pluralsight.models;

import java.math.BigDecimal;

// One row of the Products table, as an object.
// Only the three columns this program reads. The price is money, so it is a BigDecimal.
public class Product {
    private int id;
    private String name;
    private BigDecimal price;

    public Product(int id, String name, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
