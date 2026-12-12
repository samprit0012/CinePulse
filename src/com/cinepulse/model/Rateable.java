package com.cinepulse.model;

import java.util.List;

public interface Rateable {
    void addReview(Review review);
    double getAverageRating();
    List<Review> getReviews();
}
