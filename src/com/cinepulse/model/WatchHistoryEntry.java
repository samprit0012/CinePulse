package com.cinepulse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WatchHistoryEntry {
    private final String historyId;
    private final String userId;
    private final String mediaId;
    private final String mediaTitle;
    private final int progressPercent;
    private final LocalDateTime watchedAt;

    public WatchHistoryEntry(String historyId, String userId, String mediaId, String mediaTitle, int progressPercent) {
        this.historyId = historyId;
        this.userId = userId;
        this.mediaId = mediaId;
        this.mediaTitle = mediaTitle;
        this.progressPercent = Math.max(0, Math.min(100, progressPercent));
        this.watchedAt = LocalDateTime.now();
    }

    public String getHistoryId() {
        return historyId;
    }

    public String getUserId() {
        return userId;
    }

    public String getMediaId() {
        return mediaId;
    }

    public String getMediaTitle() {
        return mediaTitle;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public LocalDateTime getWatchedAt() {
        return watchedAt;
    }

    public String getFormattedTime() {
        return watchedAt.format(DateTimeFormatter.ofPattern("dd MMM, HH:mm"));
    }

    @Override
    public String toString() {
        return mediaTitle + " (" + progressPercent + "%) - " + getFormattedTime();
    }
}
