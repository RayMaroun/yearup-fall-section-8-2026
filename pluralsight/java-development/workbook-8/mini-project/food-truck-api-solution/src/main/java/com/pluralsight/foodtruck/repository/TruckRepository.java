package com.pluralsight.foodtruck.repository;

import com.pluralsight.foodtruck.models.Truck;
import org.springframework.data.jpa.repository.JpaRepository;

// Reads and writes the trucks table. Spring writes the class for us.
public interface TruckRepository extends JpaRepository<Truck, Integer> {

    // Ticket 4. Finder method: Spring builds the query from the name
    boolean existsByNameAndCity(String name, String city);
}
