package com.pluralsight.models;

// One row of the Suppliers table, as a Java object.
// Only the four columns this program needs.
public class Supplier {
    private int id;
    private String companyName;
    private String contactName;
    private String country;

    public Supplier(int id, String companyName, String contactName, String country) {
        this.id = id;
        this.companyName = companyName;
        this.contactName = contactName;
        this.country = country;
    }

    public int getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getContactName() {
        return contactName;
    }

    public String getCountry() {
        return country;
    }
}
