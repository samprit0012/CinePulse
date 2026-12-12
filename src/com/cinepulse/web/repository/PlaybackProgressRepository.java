package com.cinepulse.web.repository;

import com.cinepulse.web.domain.PlaybackProgress;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaybackProgressRepository extends JpaRepository<PlaybackProgress, Long> {
    Optional<PlaybackProgress> findByAccountIdAndMovieId(Long accountId, String movieId);
    void deleteAllByMovieId(String movieId);
}
