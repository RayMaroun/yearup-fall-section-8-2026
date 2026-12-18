package com.pluralsight.sneakerdrops.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// A company that makes sneakers. As an entity, this class is also the table "brands".
// Its headquarters field is an object, so the JSON of a brand carries
// a "headquarters" object inside it.
@Entity
@Table(name = "brands")
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "brand_id")
    private int brandId;

    @Column(name = "name")
    private String name;

    // An object cannot go in one column. @Embedded stores the fields of the
    // headquarters (city, country) as columns of this table, the brands table.
    @Embedded
    private Headquarters headquarters;

    // JPA needs an empty constructor: it creates the object first, then fills each field from the row.
    public Brand() {
    }

    public Brand(int brandId, String name, Headquarters headquarters) {
        this.brandId = brandId;
        this.name = name;
        this.headquarters = headquarters;
    }

    public int getBrandId() {
        return brandId;
    }

    public void setBrandId(int brandId) {
        this.brandId = brandId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Headquarters getHeadquarters() {
        return headquarters;
    }

    public void setHeadquarters(Headquarters headquarters) {
        this.headquarters = headquarters;
    }
}
