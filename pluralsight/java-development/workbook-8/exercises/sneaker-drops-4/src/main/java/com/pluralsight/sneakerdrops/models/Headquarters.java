package com.pluralsight.sneakerdrops.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// Where a brand has its main office. A Brand holds one of these,
// so in the JSON it appears as an object inside the brand object.
// @Embeddable: this class has no table of its own. Its fields become
// columns of the table of the class that holds it, the brands table.
@Embeddable
public class Headquarters {

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    // JPA needs an empty constructor here too.
    public Headquarters() {
    }

    public Headquarters(String city, String country) {
        this.city = city;
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
