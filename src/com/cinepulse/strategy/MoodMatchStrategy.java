package com.cinepulse.strategy;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.MediaContent;

public class MoodMatchStrategy implements RecommendationStrategy {
    @Override
    public String getStrategyName() {
        return "Mood-First Match";
    }

    @Override
    public double score(MediaContent media, MoodTag selectedMood, int availableMinutes) {
        double moodScore = (selectedMood == null || media.getMoodTags().contains(selectedMood)) ? 70.0 : 18.0;
        double ratingBonus = (media.getAverageRating() / 5.0) * 20.0;
        double durationBonus = media.getDurationMinutes() <= availableMinutes ? 10.0 : 3.0;
        return Math.min(99.0, Math.round((moodScore + ratingBonus + durationBonus) * 10.0) / 10.0);
    }
}
