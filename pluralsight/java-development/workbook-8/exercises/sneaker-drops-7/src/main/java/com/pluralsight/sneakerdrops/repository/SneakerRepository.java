package com.pluralsight.sneakerdrops.repository;

import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the sneakers table. This is only an interface:
// Spring writes the class behind it when the app starts.
// Sneaker is the entity, Integer the type of its id (an object type, so int becomes Integer).
public interface SneakerRepository extends JpaRepository<Sneaker, Integer> {

    // A finder method: Spring reads the name and builds the query.
    // findByBrand becomes: select ... from sneakers where brand = ?
    List<Sneaker> findByBrand(String brand);

    // True when a row already has this brand and this model.
    // Becomes: select ... from sneakers where brand = ? and model = ?
    boolean existsByBrandAndModel(String brand, String model);
}
