package com.cinepulse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Review {
    private final String reviewId;
    private final String mediaId;
    private final String userId;
    private final String authorName;
    private final int stars;
    private final String comment;
    private final LocalDateTime createdAt;

    public Review(String reviewId, String mediaId, String userId, String authorName, int stars, String comment) {
        this.reviewId = reviewId;
        this.mediaId = mediaId;
        this.userId = userId;
        this.authorName = authorName;
        this.stars = Math.max(1, Math.min(5, stars));
        this.comment = comment == null ? "" : comment.trim();
        this.createdAt = LocalDateTime.now();
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getMediaId() {
        return mediaId;
    }

    public String getUserId() {
        return userId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public int getStars() {
        return stars;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getFormattedTimestamp() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd MMM HH:mm"));
    }
}
