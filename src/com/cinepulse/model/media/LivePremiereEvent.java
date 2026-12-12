package com.cinepulse.model.media;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.StreamQuality;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

public class LivePremiereEvent extends MediaContent {
    private final LocalDateTime scheduledTime;
    private final String hostDirector;
    private final int seatCapacity;
    private final Set<String> reservedUserIds;

    public LivePremiereEvent(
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
            LocalDateTime scheduledTime,
            String hostDirector,
            int seatCapacity,
            Set<String> initialReservedUsers) {
        super(mediaId, title, genre, synopsis, releaseYear, durationMinutes, baseRating, totalViews, maxAvailableQuality, moodTags);
        this.scheduledTime = scheduledTime;
        this.hostDirector = hostDirector;
        this.seatCapacity = Math.max(10, seatCapacity);
        this.reservedUserIds = new HashSet<>(initialReservedUsers == null ? Set.of() : initialReservedUsers);
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public String getFormattedSchedule() {
        return scheduledTime.format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a"));
    }

    public String getHostDirector() {
        return hostDirector;
    }

    public int getSeatCapacity() {
        return seatCapacity;
    }

    public int getReservedCount() {
        return reservedUserIds.size();
    }

    public int getRemainingSeats() {
        return Math.max(0, seatCapacity - reservedUserIds.size());
    }

    public boolean isSeatReserved(String userId) {
        return reservedUserIds.contains(userId);
    }

    public boolean reserveSeat(String userId) {
        if (reservedUserIds.contains(userId)) {
            return true;
        }
        if (reservedUserIds.size() >= seatCapacity) {
            return false;
        }
        return reservedUserIds.add(userId);
    }

    public double getPremiereUrgencyBonus() {
        long hoursAway = ChronoUnit.HOURS.between(LocalDateTime.now(), scheduledTime);
        if (hoursAway <= 2) {
            return 25.0;
        }
        if (hoursAway <= 12) {
            return 16.0;
        }
        if (hoursAway <= 48) {
            return 8.0;
        }
        return 3.0;
    }

    @Override
    public double calculateEngagementScore() {
        double fillRate = (double) reservedUserIds.size() / seatCapacity;
        double ratingFactor = getAverageRating() * 12.0;
        return Math.round((ratingFactor + (fillRate * 28.0) + getPremiereUrgencyBonus()) * 10.0) / 10.0;
    }

    @Override
    public String getFormattedDuration() {
        return "LIVE • " + getDurationMinutes() + "m (" + getRemainingSeats() + " seats left)";
    }

    @Override
    public String playPreview() {
        return "Entering Live Premiere Lobby for \"" + getTitle() + "\" hosted by " + hostDirector
                + " at " + getFormattedSchedule() + " (" + reservedUserIds.size() + "/" + seatCapacity + " seats filled).";
    }

    @Override
    public String getFormatLabel() {
        return "LIVE PREMIERE";
    }
}
