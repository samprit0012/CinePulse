package com.cinepulse.model.media;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.Rateable;
import com.cinepulse.model.Review;
import com.cinepulse.model.StreamQuality;
import com.cinepulse.model.Streamable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public abstract class MediaContent implements Streamable, Rateable, Comparable<MediaContent> {
    private final String mediaId;
    private String title;
    private String genre;
    private String synopsis;
    private int releaseYear;
    private int durationMinutes;
    private double baseRating;
    private int totalViews;
    private StreamQuality maxAvailableQuality;
    private String streamUrl;
    private final Set<MoodTag> moodTags;
    private final List<Review> reviews;

    protected MediaContent(
            String mediaId,
            String title,
            String genre,
            String synopsis,
            int releaseYear,
            int durationMinutes,
            double baseRating,
            int totalViews,
            StreamQuality maxAvailableQuality,
            Set<MoodTag> moodTags) {
        this.mediaId = Objects.requireNonNull(mediaId, "mediaId cannot be null");
        this.title = title;
        this.genre = genre;
        this.synopsis = synopsis;
        this.releaseYear = releaseYear;
        this.durationMinutes = durationMinutes;
        this.baseRating = baseRating;
        this.totalViews = totalViews;
        this.maxAvailableQuality = maxAvailableQuality;
        this.streamUrl = "https://stream.cinepulse.local/v1/" + mediaId + "/master.m3u8";
        this.moodTags = new HashSet<>(moodTags == null ? Collections.emptySet() : moodTags);
        this.reviews = new ArrayList<>();
    }

    public abstract double calculateEngagementScore();

    public abstract String getFormattedDuration();

    @Override
    public abstract String playPreview();

    public abstract String getFormatLabel();

    public String getMediaId() {
        return mediaId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getTotalViews() {
        return totalViews;
    }

    public void incrementViews() {
        this.totalViews++;
    }

    public Set<MoodTag> getMoodTags() {
        return Collections.unmodifiableSet(moodTags);
    }

    public void setMoodTags(Set<MoodTag> tags) {
        this.moodTags.clear();
        if (tags != null) {
            this.moodTags.addAll(tags);
        }
    }

    @Override
    public String getStreamUrl() {
        return streamUrl;
    }

    @Override
    public StreamQuality getMaxAvailableQuality() {
        return maxAvailableQuality;
    }

    public void setMaxAvailableQuality(StreamQuality maxAvailableQuality) {
        this.maxAvailableQuality = maxAvailableQuality;
    }

    @Override
    public void addReview(Review review) {
        if (review != null) {
            reviews.add(review);
        }
    }

    @Override
    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return baseRating;
        }
        double sum = baseRating * 4.0;
        for (Review r : reviews) {
            sum += r.getStars();
        }
        return Math.round((sum / (4.0 + reviews.size())) * 10.0) / 10.0;
    }

    @Override
    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    @Override
    public int compareTo(MediaContent other) {
        int ratingCmp = Double.compare(other.getAverageRating(), this.getAverageRating());
        if (ratingCmp != 0) {
            return ratingCmp;
        }
        int viewCmp = Integer.compare(other.getTotalViews(), this.getTotalViews());
        if (viewCmp != 0) {
            return viewCmp;
        }
        return this.mediaId.compareTo(other.mediaId);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof MediaContent)) {
            return false;
        }
        MediaContent other = (MediaContent) obj;
        return mediaId.equals(other.mediaId);
    }

    @Override
    public int hashCode() {
        return mediaId.hashCode();
    }

    @Override
    public String toString() {
        return title + " [" + getFormatLabel() + "] (" + getAverageRating() + "★)";
    }
}
