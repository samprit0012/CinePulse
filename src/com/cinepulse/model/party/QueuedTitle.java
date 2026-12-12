package com.cinepulse.model.party;

import com.cinepulse.model.media.MediaContent;

public class QueuedTitle implements Comparable<QueuedTitle> {
    private final MediaContent media;
    private final double priorityScore;
    private final String reason;

    public QueuedTitle(MediaContent media, double priorityScore, String reason) {
        this.media = media;
        this.priorityScore = priorityScore;
        this.reason = reason;
    }

    public MediaContent getMedia() {
        return media;
    }

    public double getPriorityScore() {
        return priorityScore;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public int compareTo(QueuedTitle other) {
        int cmp = Double.compare(other.priorityScore, this.priorityScore);
        if (cmp != 0) {
            return cmp;
        }
        return this.media.getTitle().compareTo(other.media.getTitle());
    }

    @Override
    public String toString() {
        return media.getTitle() + " [" + Math.round(priorityScore) + " pts • " + reason + "]";
    }
}
