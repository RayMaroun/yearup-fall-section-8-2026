package com.pluralsight.foodtruck.service;

import com.pluralsight.foodtruck.models.Review;
import com.pluralsight.foodtruck.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// The work on reviews: reading them and saving a new one.
// Ticket 2: a new class.
@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    // Every review, or only the reviews of one truck when truckId is given
    public List<Review> search(Integer truckId) {
        if (truckId == null) {
            return reviewRepository.findAll();
        }
        return reviewRepository.findByTruckId(truckId);
    }

    public Review getById(int id) {
        return reviewRepository.findById(id).orElse(null);
    }

    // The user id comes from the login, never from the body
    public Review create(int userId, Review review) {
        review.setReviewId(0);
        review.setUserId(userId);
        return reviewRepository.save(review);
    }
}
