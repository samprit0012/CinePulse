package com.cinepulse.model.media;

public class Episode {
    private final String episodeId;
    private final int seasonNumber;
    private final int episodeNumber;
    private final String title;
    private final int durationMinutes;
    private final String summary;

    public Episode(String episodeId, int seasonNumber, int episodeNumber, String title, int durationMinutes, String summary) {
        this.episodeId = episodeId;
        this.seasonNumber = seasonNumber;
        this.episodeNumber = episodeNumber;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.summary = summary;
    }

    public String getEpisodeId() {
        return episodeId;
    }

    public int getSeasonNumber() {
        return seasonNumber;
    }

    public int getEpisodeNumber() {
        return episodeNumber;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getSummary() {
        return summary;
    }

    @Override
    public String toString() {
        return "S" + seasonNumber + "E" + episodeNumber + ": " + title + " (" + durationMinutes + "m)";
    }
}
