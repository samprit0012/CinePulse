package com.cinepulse.strategy;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.MediaContent;

public class TimeFitStrategy implements RecommendationStrategy {
    @Override
    public String getStrategyName() {
        return "Time-Window Fit";
    }

    @Override
    public double score(MediaContent media, MoodTag selectedMood, int availableMinutes) {
        int duration = media.getDurationMinutes();
        double timeScore;
        if (duration <= availableMinutes) {
            double utilization = Math.min(1.0, (double) duration / Math.max(15, availableMinutes));
            timeScore = 52.0 + (utilization * 24.0);
        } else {
            int overflow = duration - availableMinutes;
            timeScore = Math.max(8.0, 45.0 - (overflow * 0.6));
        }
        double moodBonus = (selectedMood == null || media.getMoodTags().contains(selectedMood)) ? 15.0 : 4.0;
        double ratingBonus = (media.getAverageRating() / 5.0) * 9.0;
        return Math.min(99.0, Math.round((timeScore + moodBonus + ratingBonus) * 10.0) / 10.0);
    }
}
