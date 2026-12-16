package com.pluralsight.sneakerdrops.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// One sneaker for sale. As an entity, this class is also a table:
// the class is the table "sneakers", each field a column, each object a row.
@Entity
@Table(name = "sneakers")
public class Sneaker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sneaker_id")
    private int sneakerId;

    @Column(name = "brand")
    private String brand;

    @Column(name = "model")
    private String model;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "release_year")
    private int releaseYear;

    @Column(name = "limited_edition")
    private boolean limitedEdition;

    // JPA needs an empty constructor: it creates the object first, then fills each field from the row.
    public Sneaker() {
    }

    public Sneaker(int sneakerId, String brand, String model, BigDecimal price, int releaseYear, boolean limitedEdition) {
        this.sneakerId = sneakerId;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.releaseYear = releaseYear;
        this.limitedEdition = limitedEdition;
    }

    public int getSneakerId() {
        return sneakerId;
    }

    public void setSneakerId(int sneakerId) {
        this.sneakerId = sneakerId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public boolean isLimitedEdition() {
        return limitedEdition;
    }

    public void setLimitedEdition(boolean limitedEdition) {
        this.limitedEdition = limitedEdition;
    }
}
