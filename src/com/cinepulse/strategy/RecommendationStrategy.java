package com.cinepulse.strategy;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.media.MediaContent;

public interface RecommendationStrategy {
    String getStrategyName();
    double score(MediaContent media, MoodTag selectedMood, int availableMinutes);
}
