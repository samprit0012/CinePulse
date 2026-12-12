package com.cinepulse.web.domain;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "cinepulse_playback_progress", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"account_id", "movie_id"})
})
public class PlaybackProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "movie_id", nullable = false, length = 36)
    private String movieId;

    @Column(nullable = false)
    private int watchedSeconds;

    private LocalDateTime lastHeartbeatAt;

    protected PlaybackProgress() {
    }

    public PlaybackProgress(Long accountId, String movieId) {
        this.accountId = accountId;
        this.movieId = movieId;
    }

    public int getWatchedSeconds() { return watchedSeconds; }
    public LocalDateTime getLastHeartbeatAt() { return lastHeartbeatAt; }

    public void setLastHeartbeatAt(LocalDateTime lastHeartbeatAt) {
        this.lastHeartbeatAt = lastHeartbeatAt;
    }

    public int addWatchedSeconds(int seconds) {
        watchedSeconds = Math.max(0, watchedSeconds + seconds);
        return watchedSeconds;
    }
}
