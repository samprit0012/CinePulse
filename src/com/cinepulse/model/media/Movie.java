package com.cinepulse.model.media;

import com.cinepulse.model.Downloadable;
import com.cinepulse.model.MoodTag;
import com.cinepulse.model.StreamQuality;
import java.util.Set;

public class Movie extends MediaContent implements Downloadable {
    private String director;
    private double downloadSizeMb;

    public Movie(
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
            String director,
            double downloadSizeMb) {
        super(mediaId, title, genre, synopsis, releaseYear, durationMinutes, baseRating, totalViews, maxAvailableQuality, moodTags);
        this.director = director;
        this.downloadSizeMb = downloadSizeMb;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    @Override
    public double calculateEngagementScore() {
        double ratingFactor = getAverageRating() * 14.0;
        double popularityFactor = Math.min(30.0, Math.log10(Math.max(10, getTotalViews())) * 7.0);
        return Math.round((ratingFactor + popularityFactor) * 10.0) / 10.0;
    }

    @Override
    public String getFormattedDuration() {
        int hours = getDurationMinutes() / 60;
        int mins = getDurationMinutes() % 60;
        return hours > 0 ? hours + "h " + mins + "m" : mins + "m";
    }

    @Override
    public String playPreview() {
        return "Playing theatrical trailer for \"" + getTitle() + "\" directed by " + director
                + " (" + getFormattedDuration() + ", " + getMaxAvailableQuality().getLabel() + ").";
    }

    @Override
    public String getFormatLabel() {
        return "MOVIE";
    }

    @Override
    public double getDownloadSizeMb() {
        return downloadSizeMb;
    }

    @Override
    public String prepareOfflinePackage(StreamQuality quality) {
        double scale = quality == StreamQuality.UHD_4K ? 1.8 : (quality == StreamQuality.HD_1080P ? 1.0 : 0.45);
        long size = Math.round(downloadSizeMb * scale);
        return getTitle() + " (" + quality.getLabel() + ", " + size + " MB encrypted offline bundle)";
    }
}
