package com.pluralsight.foodtruck.repository;

import com.pluralsight.foodtruck.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the orders table. Spring writes the class for us.
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // Ticket 7. Finder method: every order of one user
    List<Order> findByUserId(int userId);
}
