package com.pluralsight.foodtruck.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// One dish on a truck's menu, and one row of the menu_items table.
@Entity
@Table(name = "menu_items")
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_item_id")
    private int menuItemId;

    // The truck that sells this dish: a plain id, the same number as trucks.truck_id
    @Column(name = "truck_id")
    private int truckId;

    @Column(name = "name")
    private String name;

    // Money is always BigDecimal, never double
    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "vegetarian")
    private boolean vegetarian;

    public MenuItem() {
    }

    public MenuItem(int menuItemId, int truckId, String name, BigDecimal price, boolean vegetarian) {
        this.menuItemId = menuItemId;
        this.truckId = truckId;
        this.name = name;
        this.price = price;
        this.vegetarian = vegetarian;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }

    public int getTruckId() {
        return truckId;
    }

    public void setTruckId(int truckId) {
        this.truckId = truckId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }
}
