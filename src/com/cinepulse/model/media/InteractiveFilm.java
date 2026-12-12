package com.cinepulse.model.media;

import com.cinepulse.model.Downloadable;
import com.cinepulse.model.MoodTag;
import com.cinepulse.model.StreamQuality;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class InteractiveFilm extends MediaContent implements Downloadable {
    private final String rootNodeId;
    private final Map<String, StoryNode> storyGraph;
    private final int totalEndings;

    public InteractiveFilm(
            String mediaId,
            String title,
            String genre,
            String synopsis,
            int releaseYear,
            int durationMinutes,
            double baseRating,
            int totalViews,
            StreamQuality maxAvailableQuality,
            Set<MoodTag> moodTags,
            String rootNodeId,
            Map<String, StoryNode> storyGraph,
            int totalEndings) {
        super(mediaId, title, genre, synopsis, releaseYear, durationMinutes, baseRating, totalViews, maxAvailableQuality, moodTags);
        this.rootNodeId = rootNodeId;
        this.storyGraph = new HashMap<>(storyGraph == null ? Collections.emptyMap() : storyGraph);
        this.totalEndings = Math.max(1, totalEndings);
    }

    public String getRootNodeId() {
        return rootNodeId;
    }

    public StoryNode getRootNode() {
        return storyGraph.get(rootNodeId);
    }

    public StoryNode getNode(String nodeId) {
        return storyGraph.get(nodeId);
    }

    public Map<String, StoryNode> getStoryGraph() {
        return Collections.unmodifiableMap(storyGraph);
    }

    public int getTotalEndings() {
        return totalEndings;
    }

    @Override
    public double calculateEngagementScore() {
        double replayabilityBoost = totalEndings * 5.0;
        double ratingFactor = getAverageRating() * 13.5;
        double viewFactor = Math.min(20.0, Math.log10(Math.max(10, getTotalViews())) * 5.0);
        return Math.round((ratingFactor + replayabilityBoost + viewFactor) * 10.0) / 10.0;
    }

    @Override
    public String getFormattedDuration() {
        return getDurationMinutes() + "m • " + totalEndings + " Endings";
    }

    @Override
    public String playPreview() {
        return "Launching interactive branching preview for \"" + getTitle() + "\" ("
                + storyGraph.size() + " decision scenes, " + totalEndings + " unlockable endings).";
    }

    @Override
    public String getFormatLabel() {
        return "INTERACTIVE";
    }

    @Override
    public double getDownloadSizeMb() {
        return 1450.0 + (storyGraph.size() * 110.0);
    }

    @Override
    public String prepareOfflinePackage(StreamQuality quality) {
        double scale = quality == StreamQuality.UHD_4K ? 1.6 : (quality == StreamQuality.HD_1080P ? 1.0 : 0.5);
        long size = Math.round(getDownloadSizeMb() * scale);
        return getTitle() + " Interactive Branch Bundle (" + storyGraph.size() + " nodes, " + quality.getLabel() + ", " + size + " MB)";
    }
}
