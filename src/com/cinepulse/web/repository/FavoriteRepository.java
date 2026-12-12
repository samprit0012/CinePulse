package com.cinepulse.web.repository;

import com.cinepulse.web.domain.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findAllByAccountId(Long accountId);
    Optional<Favorite> findByAccountIdAndMovieId(Long accountId, String movieId);
    void deleteByAccountIdAndMovieId(Long accountId, String movieId);
    void deleteAllByMovieId(String movieId);
    long countByMovieId(String movieId);
}
