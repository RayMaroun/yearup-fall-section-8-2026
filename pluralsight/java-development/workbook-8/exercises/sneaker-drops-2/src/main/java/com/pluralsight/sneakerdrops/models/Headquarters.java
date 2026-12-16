package com.pluralsight.sneakerdrops.models;

// Where a brand has its main office. A Brand holds one of these,
// so in the JSON it appears as an object inside the brand object.
public class Headquarters {

    private String city;
    private String country;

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
