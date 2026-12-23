package com.pluralsight.plantshop.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// One plant the shop sells. One object is one row of the plants table.
@Entity
@Table(name = "plants")
public class Plant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plant_id")
    private int plantId;

    @NotBlank(message = "A plant needs a name")
    @Column(name = "name")
    private String name;

    @NotBlank(message = "A plant needs a category")
    @Column(name = "category")
    private String category;

    @NotNull(message = "A plant needs a price")
    @Min(value = 0, message = "The price cannot be negative")
    @Column(name = "price")
    private BigDecimal price;

    @Min(value = 0, message = "The stock cannot be negative")
    @Column(name = "stock")
    private int stock;

    @Column(name = "pet_safe")
    private boolean petSafe;

    public Plant() {
    }

    public Plant(int plantId, String name, String category, BigDecimal price, int stock, boolean petSafe) {
        this.plantId = plantId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.petSafe = petSafe;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public boolean isPetSafe() {
        return petSafe;
    }

    public void setPetSafe(boolean petSafe) {
        this.petSafe = petSafe;
    }
}
