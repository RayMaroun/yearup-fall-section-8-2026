package com.pluralsight.plantshop.repository;

import com.pluralsight.plantshop.models.Plant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the plants table. Spring writes the class behind this interface.
public interface PlantRepository extends JpaRepository<Plant, Integer> {
    // Spring reads the name and writes: SELECT ... WHERE category = ?
    List<Plant> findByCategory(String category);

    // SELECT ... WHERE name = ?, answered with true or false
    boolean existsByName(String name);
}
