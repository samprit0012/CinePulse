package com.cinepulse.web.api;

import com.cinepulse.web.api.ApiDtos.HeartbeatRequest;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.Movie;
import com.cinepulse.web.service.MovieService;
import com.cinepulse.web.service.PlaybackService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api")
public class PlaybackController {
    private final MovieService movieService;
    private final PlaybackService playbackService;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public PlaybackController(MovieService movieService, PlaybackService playbackService) {
        this.movieService = movieService;
        this.playbackService = playbackService;
    }

    @PostMapping("/playback/{movieId}/start")
    Map<String, Object> start(Authentication authentication, @PathVariable String movieId) {
        Account account = AuthController.accountFor(authentication);
        Movie movie = movieService.findActiveMovie(movieId);
        return playbackService.start(account, movie);
    }

    @PostMapping("/playback/{movieId}/heartbeat")
    Map<String, Object> heartbeat(
            Authentication authentication,
            @PathVariable String movieId,
            @RequestBody HeartbeatRequest request) {
        Account account = AuthController.accountFor(authentication);
        Movie movie = movieService.findActiveMovie(movieId);
        return playbackService.heartbeat(account, movie, request.playing());
    }

    @GetMapping("/movies/{movieId}/stream")
    @Transactional(readOnly = true)
    ResponseEntity<StreamingResponseBody> stream(
            Authentication authentication,
            @PathVariable String movieId,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String range,
            @RequestHeader(value = "If-Range", required = false) String ifRange,
            HttpServletRequest servletRequest) throws Exception {
        Account account = AuthController.accountFor(authentication);
        Movie movie = movieService.findActiveMovie(movieId);
        playbackService.ensureStreamAllowed(account, movie);

        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(movie.getStreamUrl()))
                .timeout(Duration.ofSeconds(45))
                .header("Accept", servletRequest.getHeader(HttpHeaders.ACCEPT) == null
                        ? "*/*" : servletRequest.getHeader(HttpHeaders.ACCEPT))
                .GET();
        if (range != null) {
            request.header(HttpHeaders.RANGE, range);
        }
        if (ifRange != null) {
            request.header("If-Range", ifRange);
        }

        HttpResponse<InputStream> upstream;
        try {
            upstream = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host interrupted the stream request.");
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host could not be reached.");
        }

        int status = upstream.statusCode();
        if (status < 200 || status >= 300) {
            upstream.body().close();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host rejected the stream request.");
        }

        HttpHeaders headers = new HttpHeaders();
        copyHeader(upstream, headers, HttpHeaders.CONTENT_TYPE);
        copyHeader(upstream, headers, HttpHeaders.CONTENT_LENGTH);
        copyHeader(upstream, headers, HttpHeaders.CONTENT_RANGE);
        copyHeader(upstream, headers, HttpHeaders.ACCEPT_RANGES);
        copyHeader(upstream, headers, HttpHeaders.ETAG);
        copyHeader(upstream, headers, HttpHeaders.LAST_MODIFIED);
        headers.setCacheControl("private, no-store");
        headers.set("X-Content-Type-Options", "nosniff");

        StreamingResponseBody body = outputStream -> {
            try (InputStream input = upstream.body()) {
                input.transferTo(outputStream);
            }
        };
        return ResponseEntity.status(status).headers(headers).body(body);
    }

    private static void copyHeader(HttpResponse<?> response, HttpHeaders headers, String name) {
        response.headers().firstValue(name).ifPresent(value -> headers.set(name, value));
    }
}
