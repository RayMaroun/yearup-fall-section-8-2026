package com.pluralsight.foodtruck.repository;

import com.pluralsight.foodtruck.models.OrderLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the order_lines table. Spring writes the class for us.
public interface OrderLineRepository extends JpaRepository<OrderLine, Integer> {

    // Finder method: every line of one order
    List<OrderLine> findByOrderId(int orderId);
}
