package com.pluralsight.sneakerdrops.repository;

import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.data.jpa.repository.JpaRepository;

// Reads and writes the sneakers table. This is only an interface:
// Spring writes the class behind it when the app starts.
// Sneaker is the entity, Integer the type of its id (an object type, so int becomes Integer).
public interface SneakerRepository extends JpaRepository<Sneaker, Integer> {
}
