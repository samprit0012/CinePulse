package com.cinepulse.model.media;

import com.cinepulse.model.Downloadable;
import com.cinepulse.model.MoodTag;
import com.cinepulse.model.StreamQuality;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class WebSeries extends MediaContent implements Downloadable {
    private final int seasonCount;
    private final List<Episode> episodes;

    public WebSeries(
            String mediaId,
            String title,
            String genre,
            String synopsis,
            int releaseYear,
            double baseRating,
            int totalViews,
            StreamQuality maxAvailableQuality,
            Set<MoodTag> moodTags,
            int seasonCount,
            List<Episode> episodes) {
        super(mediaId, title, genre, synopsis, releaseYear, computeAverageEpisodeDuration(episodes), baseRating, totalViews, maxAvailableQuality, moodTags);
        this.seasonCount = Math.max(1, seasonCount);
        this.episodes = new ArrayList<>(episodes == null ? Collections.emptyList() : episodes);
    }

    private static int computeAverageEpisodeDuration(List<Episode> eps) {
        if (eps == null || eps.isEmpty()) {
            return 45;
        }
        int total = 0;
        for (Episode ep : eps) {
            total += ep.getDurationMinutes();
        }
        return Math.max(1, total / eps.size());
    }

    public int getSeasonCount() {
        return seasonCount;
    }

    public List<Episode> getEpisodes() {
        return Collections.unmodifiableList(episodes);
    }

    public int calculateTotalBingeMinutes() {
        int total = 0;
        for (Episode ep : episodes) {
            total += ep.getDurationMinutes();
        }
        return total;
    }

    public String getBingeTimeFormatted() {
        int total = calculateTotalBingeMinutes();
        int hours = total / 60;
        int mins = total % 60;
        return hours + "h " + mins + "m total binge (" + episodes.size() + " eps)";
    }

    @Override
    public double calculateEngagementScore() {
        double bingeBonus = Math.min(18.0, episodes.size() * 2.5);
        double ratingFactor = getAverageRating() * 13.0;
        double viewFactor = Math.min(22.0, Math.log10(Math.max(10, getTotalViews())) * 5.5);
        return Math.round((ratingFactor + bingeBonus + viewFactor) * 10.0) / 10.0;
    }

    @Override
    public String getFormattedDuration() {
        return seasonCount + "S • " + episodes.size() + " Eps (~" + getDurationMinutes() + "m/ep)";
    }

    @Override
    public String playPreview() {
        String firstEp = episodes.isEmpty() ? "Pilot" : episodes.get(0).toString();
        return "Streaming series recap & opening clip for \"" + getTitle() + "\" — starting with " + firstEp + ".";
    }

    @Override
    public String getFormatLabel() {
        return "SERIES";
    }

    @Override
    public double getDownloadSizeMb() {
        return episodes.size() * 420.0;
    }

    @Override
    public String prepareOfflinePackage(StreamQuality quality) {
        double scale = quality == StreamQuality.UHD_4K ? 1.7 : (quality == StreamQuality.HD_1080P ? 1.0 : 0.45);
        long size = Math.round(getDownloadSizeMb() * scale);
        return getTitle() + " Full Season Pack (" + episodes.size() + " eps, " + quality.getLabel() + ", " + size + " MB)";
    }
}
