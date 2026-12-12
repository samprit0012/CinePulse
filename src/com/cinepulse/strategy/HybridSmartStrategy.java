package com.cinepulse.strategy;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.LivePremiereEvent;
import com.cinepulse.model.media.MediaContent;

public class HybridSmartStrategy implements RecommendationStrategy {
    private final MoodMatchStrategy moodStrategy = new MoodMatchStrategy();
    private final TimeFitStrategy timeStrategy = new TimeFitStrategy();

    @Override
    public String getStrategyName() {
        return "Hybrid Smart Pulse";
    }

    @Override
    public double score(MediaContent media, MoodTag selectedMood, int availableMinutes) {
        double moodPart = moodStrategy.score(media, selectedMood, availableMinutes) * 0.52;
        double timePart = timeStrategy.score(media, selectedMood, availableMinutes) * 0.36;
        double engagementPart = Math.min(12.0, media.calculateEngagementScore() * 0.12);
        double liveBoost = (media instanceof LivePremiereEvent) ? 4.0 : 0.0;
        return Math.min(99.0, Math.round((moodPart + timePart + engagementPart + liveBoost) * 10.0) / 10.0);
    }
}
