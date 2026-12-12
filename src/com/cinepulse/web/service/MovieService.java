package com.cinepulse.web.service;

import com.cinepulse.web.api.ApiDtos.AdminMovieView;
import com.cinepulse.web.api.ApiDtos.MovieRequest;
import com.cinepulse.web.api.ApiDtos.MovieView;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.Favorite;
import com.cinepulse.web.domain.Movie;
import com.cinepulse.web.repository.FavoriteRepository;
import com.cinepulse.web.repository.MovieRepository;
import com.cinepulse.web.repository.PlaybackProgressRepository;
import java.net.InetAddress;
import java.net.URI;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MovieService {
    private final MovieRepository movies;
    private final FavoriteRepository favorites;
    private final PlaybackProgressRepository playbackProgress;

    public MovieService(
            MovieRepository movies,
            FavoriteRepository favorites,
            PlaybackProgressRepository playbackProgress) {
        this.movies = movies;
        this.favorites = favorites;
        this.playbackProgress = playbackProgress;
    }

    @Transactional(readOnly = true)
    public List<MovieView> listFor(Account account) {
        Set<String> favoriteIds = favorites.findAllByAccountId(account.getId()).stream()
                .map(Favorite::getMovieId)
                .collect(Collectors.toSet());
        return movies.findAllByActiveTrueOrderByTitleAsc().stream()
                .map(movie -> toView(movie, favoriteIds.contains(movie.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminMovieView> listForAdmin() {
        return movies.findAll().stream()
                .map(movie -> toAdminView(movie, favorites.countByMovieId(movie.getId())))
                .toList();
    }

    @Transactional
    public AdminMovieView create(MovieRequest request) {
        validateStreamUrl(request.streamUrl(), request.premium());
        Movie movie = new Movie(
                request.title().trim(),
                request.genre().trim(),
                request.synopsis().trim(),
                request.releaseYear(),
                request.durationSeconds(),
                request.rating(),
                request.streamUrl().trim(),
                normalizeArtworkUrl(request.posterUrl()),
                normalizeArtworkUrl(request.backdropUrl()),
                request.premium());
        movie.update(
                movie.getTitle(), movie.getGenre(), movie.getSynopsis(), movie.getReleaseYear(),
                movie.getDurationSeconds(), movie.getRating(), movie.getStreamUrl(),
                movie.getPosterUrl(), movie.getBackdropUrl(),
                movie.isPremium(), request.active());
        return toAdminView(movies.save(movie), 0);
    }

    @Transactional
    public AdminMovieView update(String id, MovieRequest request) {
        validateStreamUrl(request.streamUrl(), request.premium());
        Movie movie = findMovie(id);
        movie.update(
                request.title().trim(),
                request.genre().trim(),
                request.synopsis().trim(),
                request.releaseYear(),
                request.durationSeconds(),
                request.rating(),
                request.streamUrl().trim(),
                normalizeArtworkUrl(request.posterUrl()),
                normalizeArtworkUrl(request.backdropUrl()),
                request.premium(),
                request.active());
        return toAdminView(movie, favorites.countByMovieId(id));
    }

    @Transactional
    public void delete(String id) {
        Movie movie = findMovie(id);
        favorites.deleteAllByMovieId(id);
        playbackProgress.deleteAllByMovieId(id);
        movies.delete(movie);
    }

    @Transactional(readOnly = true)
    public Movie findActiveMovie(String id) {
        return movies.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found."));
    }

    private Movie findMovie(String id) {
        return movies.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found."));
    }

    private static void validateStreamUrl(String streamUrl, boolean premium) {
        if (VideoSource.isYouTubeHost(streamUrl)) {
            if (VideoSource.youtubeVideoId(streamUrl) == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid YouTube video URL is required.");
            }
            if (premium) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "YouTube videos can only be used for free titles.");
            }
            return;
        }
        validatePublicHttpsUrl(streamUrl, "stream");
    }

    private static String normalizeArtworkUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        validatePublicHttpsUrl(normalized, "artwork");
        return normalized;
    }

    private static void validatePublicHttpsUrl(String url, String resourceName) {
        URI uri;
        try {
            uri = URI.create(url.trim());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, resourceName + " URL is invalid.");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only public HTTPS " + resourceName + " URLs are allowed.");
        }
        try {
            for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                        || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                        || address.isMulticastAddress()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Private network " + resourceName + " URLs are not allowed.");
                }
            }
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, resourceName + " host could not be resolved.");
        }
    }

    private static MovieView toView(Movie movie, boolean favorite) {
        return new MovieView(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getSynopsis(),
                movie.getReleaseYear(),
                movie.getDurationSeconds(),
                movie.getRating(),
                movie.getPosterUrl(),
                movie.getBackdropUrl(),
                movie.isPremium(),
                favorite);
    }

    private static AdminMovieView toAdminView(Movie movie, long favoriteCount) {
        return new AdminMovieView(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getSynopsis(),
                movie.getReleaseYear(),
                movie.getDurationSeconds(),
                movie.getRating(),
                movie.getStreamUrl(),
                movie.getPosterUrl(),
                movie.getBackdropUrl(),
                movie.isPremium(),
                movie.isActive(),
                favoriteCount);
    }
}
