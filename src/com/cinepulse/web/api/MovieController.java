package com.cinepulse.web.api;

import com.cinepulse.web.api.ApiDtos.MovieView;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.Favorite;
import com.cinepulse.web.domain.Movie;
import com.cinepulse.web.repository.FavoriteRepository;
import com.cinepulse.web.repository.MovieRepository;
import com.cinepulse.web.service.MovieService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class MovieController {
    private final MovieService movieService;
    private final MovieRepository movies;
    private final FavoriteRepository favorites;

    public MovieController(
            MovieService movieService,
            MovieRepository movies,
            FavoriteRepository favorites) {
        this.movieService = movieService;
        this.movies = movies;
        this.favorites = favorites;
    }

    @GetMapping("/movies")
    List<MovieView> list(Authentication authentication) {
        return movieService.listFor(AuthController.accountFor(authentication));
    }

    @GetMapping("/me/favorites")
    List<MovieView> favorites(Authentication authentication) {
        Account account = AuthController.accountFor(authentication);
        return movieService.listFor(account).stream().filter(MovieView::favorite).toList();
    }

    @PutMapping("/me/favorites/{movieId}")
    @Transactional
    Map<String, String> addFavorite(Authentication authentication, @PathVariable String movieId) {
        Account account = AuthController.accountFor(authentication);
        if (!movies.existsByIdAndActiveTrue(movieId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found.");
        }
        if (favorites.findByAccountIdAndMovieId(account.getId(), movieId).isEmpty()) {
            favorites.save(new Favorite(account.getId(), movieId));
        }
        return Map.of("message", "Added to favorites.");
    }

    @DeleteMapping("/me/favorites/{movieId}")
    @Transactional
    Map<String, String> removeFavorite(Authentication authentication, @PathVariable String movieId) {
        Account account = AuthController.accountFor(authentication);
        favorites.deleteByAccountIdAndMovieId(account.getId(), movieId);
        return Map.of("message", "Removed from favorites.");
    }
}
