package com.pluralsight.foodtruck.repository;

import com.pluralsight.foodtruck.models.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the menu_items table. Spring writes the class for us.
public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {

    // Finder method: every dish of one truck
    List<MenuItem> findByTruckId(int truckId);
}
