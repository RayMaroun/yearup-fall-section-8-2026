package com.pluralsight.sneakerdrops.models;

import java.util.List;

// The answer of GET /catalog: one object that holds both lists.
public class Catalog {

    private List<Sneaker> sneakers;
    private List<Brand> brands;

    public Catalog() {
    }

    public Catalog(List<Sneaker> sneakers, List<Brand> brands) {
        this.sneakers = sneakers;
        this.brands = brands;
    }

    public List<Sneaker> getSneakers() {
        return sneakers;
    }

    public void setSneakers(List<Sneaker> sneakers) {
        this.sneakers = sneakers;
    }

    public List<Brand> getBrands() {
        return brands;
    }

    public void setBrands(List<Brand> brands) {
        this.brands = brands;
    }
}
