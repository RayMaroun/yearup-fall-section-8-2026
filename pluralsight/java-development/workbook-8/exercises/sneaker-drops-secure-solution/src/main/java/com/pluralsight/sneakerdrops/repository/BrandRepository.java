package com.pluralsight.sneakerdrops.repository;

import com.pluralsight.sneakerdrops.models.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

// Reads and writes the brands table. Only an interface, like SneakerRepository:
// Spring writes the class behind it when the app starts.
public interface BrandRepository extends JpaRepository<Brand, Integer> {
}
