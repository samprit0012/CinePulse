package com.cinepulse.web.service;

import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.Movie;
import com.cinepulse.web.domain.PlaybackProgress;
import com.cinepulse.web.repository.PlaybackProgressRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlaybackService {
    private final PlaybackProgressRepository progressRepository;
    private final int previewSeconds;

    public PlaybackService(
            PlaybackProgressRepository progressRepository,
            @Value("${cinepulse.subscription.preview-seconds:900}") int previewSeconds) {
        this.progressRepository = progressRepository;
        this.previewSeconds = previewSeconds;
    }

    @Transactional
    public Map<String, Object> start(Account account, Movie movie) {
        String youtubeVideoId = VideoSource.youtubeVideoId(movie.getStreamUrl());
        if (youtubeVideoId != null) {
            if (movie.isPremium()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "YouTube videos can only be used for free titles.");
            }
            return Map.of(
                    "streamUrl", "https://www.youtube-nocookie.com/embed/" + youtubeVideoId + "?autoplay=1&rel=0",
                    "playerType", "youtube",
                    "premium", false,
                    "allowed", true,
                    "remainingSeconds", -1);
        }
        if (movie.isPremium() && !account.hasActiveSubscription()) {
            PlaybackProgress progress = progressRepository
                    .findByAccountIdAndMovieId(account.getId(), movie.getId())
                    .orElseGet(() -> new PlaybackProgress(account.getId(), movie.getId()));
            if (progress.getWatchedSeconds() >= previewSeconds) {
                throw previewFinished();
            }
            progress.setLastHeartbeatAt(LocalDateTime.now());
            progressRepository.save(progress);
            return Map.of(
                    "streamUrl", "/api/movies/" + movie.getId() + "/stream",
                    "playerType", "video",
                    "premium", true,
                    "allowed", true,
                    "remainingSeconds", previewSeconds - progress.getWatchedSeconds());
        }
        return Map.of(
                "streamUrl", "/api/movies/" + movie.getId() + "/stream",
                "playerType", "video",
                "premium", movie.isPremium(),
                "allowed", true,
                "remainingSeconds", -1);
    }

    @Transactional
    public Map<String, Object> heartbeat(Account account, Movie movie, boolean playing) {
        if (!movie.isPremium() || account.hasActiveSubscription()) {
            return Map.of("allowed", true, "remainingSeconds", -1);
        }

        PlaybackProgress progress = progressRepository
                .findByAccountIdAndMovieId(account.getId(), movie.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Start playback before sending progress."));
        LocalDateTime now = LocalDateTime.now();
        if (playing && progress.getLastHeartbeatAt() != null) {
            long elapsed = Duration.between(progress.getLastHeartbeatAt(), now).getSeconds();
            progress.addWatchedSeconds((int) Math.min(10, Math.max(0, elapsed)));
        }
        progress.setLastHeartbeatAt(now);
        progressRepository.save(progress);

        int remaining = Math.max(0, previewSeconds - progress.getWatchedSeconds());
        return Map.of(
                "allowed", remaining > 0,
                "remainingSeconds", remaining,
                "watchedSeconds", progress.getWatchedSeconds());
    }

    @Transactional(readOnly = true)
    public void ensureStreamAllowed(Account account, Movie movie) {
        if (!movie.isPremium() || account.hasActiveSubscription()) {
            return;
        }
        PlaybackProgress progress = progressRepository
                .findByAccountIdAndMovieId(account.getId(), movie.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Start playback before requesting the stream."));
        if (progress.getWatchedSeconds() >= previewSeconds) {
            throw previewFinished();
        }
    }

    private static ResponseStatusException previewFinished() {
        return new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED,
                "Your 15-minute free preview has ended. Subscribe to keep watching.");
    }
}
