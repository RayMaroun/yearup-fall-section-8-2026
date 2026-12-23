package com.pluralsight.foodtruck.controllers;

import com.pluralsight.foodtruck.models.Review;
import com.pluralsight.foodtruck.models.User;
import com.pluralsight.foodtruck.service.ReviewService;
import com.pluralsight.foodtruck.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

// Receives every request for /reviews and decides the answer.
// Ticket 2: a new class. Anyone may read; writing a review needs a login.
@RestController
@RequestMapping("/reviews")
@CrossOrigin
public class ReviewController {
    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    // GET /reviews and GET /reviews?truckId=1
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Review> getAll(@RequestParam(required = false) Integer truckId) {
        return reviewService.search(truckId);
    }

    // GET /reviews/2
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Review getById(@PathVariable int id) {
        Review review = reviewService.getById(id);
        if (review == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No review with id " + id);
        }
        return review;
    }

    // POST /reviews: the review is written by the user who is logged in
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Review> create(@Valid @RequestBody Review review, Principal principal) {
        User user = userService.getByUserName(principal.getName());
        Review saved = reviewService.create(user.getId(), review);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
