package com.pluralsight.foodtruck.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

// One review of a truck by a user, and one row of the reviews table.
// Ticket 2: a new class.
@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private int reviewId;

    @Column(name = "truck_id")
    private int truckId;

    // Filled in by the API from the logged-in user, never taken from the body
    @Column(name = "user_id")
    private int userId;

    @Min(value = 1, message = "A rating is 1 to 5")
    @Max(value = 5, message = "A rating is 1 to 5")
    @Column(name = "rating")
    private int rating;

    @Column(name = "comment")
    private String comment;

    public Review() {
    }

    public Review(int reviewId, int truckId, int userId, int rating, String comment) {
        this.reviewId = reviewId;
        this.truckId = truckId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public int getTruckId() {
        return truckId;
    }

    public void setTruckId(int truckId) {
        this.truckId = truckId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
