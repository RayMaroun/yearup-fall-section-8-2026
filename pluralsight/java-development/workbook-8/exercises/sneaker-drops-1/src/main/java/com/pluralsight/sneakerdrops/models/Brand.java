package com.pluralsight.sneakerdrops.models;

// A company that makes sneakers. Its headquarters field is an object,
// so the JSON of a brand carries a "headquarters" object inside it.
public class Brand {

    private int brandId;
    private String name;
    private Headquarters headquarters;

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
