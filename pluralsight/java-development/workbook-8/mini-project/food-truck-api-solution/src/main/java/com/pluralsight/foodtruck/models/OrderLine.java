package com.pluralsight.foodtruck.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// One line of an order (a dish and how many), and one row of the order_lines table.
@Entity
@Table(name = "order_lines")
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_line_id")
    private int orderLineId;

    // The order this line belongs to: the same number as orders.order_id
    @Column(name = "order_id")
    private int orderId;

    @Column(name = "menu_item_id")
    private int menuItemId;

    @Column(name = "quantity")
    private int quantity;

    // The price of one dish when the order was placed
    @Column(name = "price")
    private BigDecimal price;

    public OrderLine() {
    }

    public OrderLine(int orderLineId, int orderId, int menuItemId, int quantity, BigDecimal price) {
        this.orderLineId = orderLineId;
        this.orderId = orderId;
        this.menuItemId = menuItemId;
        this.quantity = quantity;
        this.price = price;
    }

    public int getOrderLineId() {
        return orderLineId;
    }

    public void setOrderLineId(int orderLineId) {
        this.orderLineId = orderLineId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
