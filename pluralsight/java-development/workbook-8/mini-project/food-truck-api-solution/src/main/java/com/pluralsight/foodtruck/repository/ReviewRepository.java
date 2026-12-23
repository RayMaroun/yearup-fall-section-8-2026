package com.pluralsight.foodtruck.repository;

import com.pluralsight.foodtruck.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the reviews table. Spring writes the class for us.
// Ticket 2: a new interface.
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    // Finder method: every review of one truck
    List<Review> findByTruckId(int truckId);
}
