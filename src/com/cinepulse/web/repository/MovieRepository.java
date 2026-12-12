package com.cinepulse.web.repository;

import com.cinepulse.web.domain.Movie;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, String> {
    List<Movie> findAllByActiveTrueOrderByTitleAsc();
    boolean existsByTitleIgnoreCase(String title);
    java.util.Optional<Movie> findByIdAndActiveTrue(String id);
    boolean existsByIdAndActiveTrue(String id);
    long countByActiveTrue();
    long countByActiveTrueAndPremiumTrue();
}
