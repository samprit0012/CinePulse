package com.cinepulse.service;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.Review;
import com.cinepulse.model.media.MediaContent;
import com.cinepulse.repository.MediaRepository;
import com.cinepulse.strategy.HybridSmartStrategy;
import com.cinepulse.strategy.RecommendationStrategy;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import java.util.UUID;

public class CatalogService {
    private final MediaRepository mediaRepository;
    private RecommendationStrategy activeStrategy;

    public CatalogService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
        this.activeStrategy = new HybridSmartStrategy();
    }

    public void setRecommendationStrategy(RecommendationStrategy strategy) {
        if (strategy != null) {
            this.activeStrategy = strategy;
        }
    }

    public RecommendationStrategy getActiveStrategy() {
        return activeStrategy;
    }

    public List<MediaContent> getAllMedia() {
        return mediaRepository.findAll();
    }

    public Optional<MediaContent> findById(String mediaId) {
        return mediaRepository.findById(mediaId);
    }

    public TreeSet<MediaContent> getTopRatedCatalog() {
        return mediaRepository.findTopRatedCatalog();
    }

    public void saveMedia(MediaContent media) {
        mediaRepository.save(media);
    }

    public boolean deleteMedia(String mediaId) {
        return mediaRepository.deleteById(mediaId);
    }

    public List<MediaContent> search(String titleQuery) {
        String q = titleQuery == null ? "" : titleQuery.trim().toLowerCase();
        List<MediaContent> results = new ArrayList<>();
        for (MediaContent m : mediaRepository.findAll()) {
            if (q.isEmpty()
                    || m.getTitle().toLowerCase().contains(q)
                    || m.getGenre().toLowerCase().contains(q)
                    || m.getFormatLabel().toLowerCase().contains(q)) {
                results.add(m);
            }
        }
        return results;
    }

    public List<MediaContent> search(MoodTag mood, int maxDurationMinutes) {
        List<MediaContent> results = new ArrayList<>();
        for (MediaContent m : mediaRepository.findAll()) {
            boolean moodOk = (mood == null) || m.getMoodTags().contains(mood);
            boolean timeOk = m.getDurationMinutes() <= maxDurationMinutes;
            if (moodOk && timeOk) {
                results.add(m);
            }
        }
        results.sort(Comparator.comparingDouble((MediaContent m) -> scoreMedia(m, mood, maxDurationMinutes)).reversed());
        return results;
    }

    public List<MediaContent> search(String genre, double minRating) {
        String g = genre == null ? "" : genre.trim().toLowerCase();
        List<MediaContent> results = new ArrayList<>();
        for (MediaContent m : mediaRepository.findAll()) {
            boolean genreOk = g.isEmpty() || m.getGenre().toLowerCase().contains(g);
            if (genreOk && m.getAverageRating() >= minRating) {
                results.add(m);
            }
        }
        results.sort(Comparator.comparingDouble(MediaContent::getAverageRating).reversed());
        return results;
    }

    public List<MediaContent> getAdaptiveRecommendations(MoodTag mood, int availableMinutes, String queryFilter) {
        List<MediaContent> candidates = search(queryFilter);
        candidates.sort(Comparator.comparingDouble((MediaContent m) -> scoreMedia(m, mood, availableMinutes)).reversed());
        return candidates;
    }

    public double scoreMedia(MediaContent media, MoodTag mood, int availableMinutes) {
        return activeStrategy.score(media, mood, availableMinutes);
    }

    public Review addReview(MediaContent media, String userId, String authorName, int stars, String comment) {
        String reviewId = "REV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Review review = new Review(reviewId, media.getMediaId(), userId, authorName, stars, comment);
        media.addReview(review);
        mediaRepository.save(media);
        return review;
    }
}
