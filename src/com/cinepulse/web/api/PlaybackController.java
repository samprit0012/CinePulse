package com.cinepulse.web.api;

import com.cinepulse.web.api.ApiDtos.HeartbeatRequest;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.Movie;
import com.cinepulse.web.service.MovieService;
import com.cinepulse.web.service.PlaybackService;
import com.cinepulse.web.service.VideoSource;
import jakarta.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.io.IOException;
import java.net.InetAddress;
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
    private static final int MAX_STREAM_REDIRECTS = 5;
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
        if (VideoSource.youtubeVideoId(movie.getStreamUrl()) != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "YouTube titles must be played through the embedded player.");
        }
        playbackService.ensureStreamAllowed(account, movie);

        String accept = servletRequest.getHeader(HttpHeaders.ACCEPT) == null
                ? "*/*" : servletRequest.getHeader(HttpHeaders.ACCEPT);
        HttpResponse<InputStream> upstream = requestStream(
                URI.create(movie.getStreamUrl()), accept, range, ifRange);

        int status = upstream.statusCode();
        if (status < 200 || status >= 300) {
            closeUpstream(upstream.body());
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

    private HttpResponse<InputStream> requestStream(URI uri, String accept, String range, String ifRange) {
        URI currentUri = uri;
        for (int redirectCount = 0; ; redirectCount++) {
            validatePublicHttpsUri(currentUri);
            HttpRequest.Builder request = HttpRequest.newBuilder(currentUri)
                    .timeout(Duration.ofSeconds(45))
                    .header("Accept", accept)
                    .GET();
            if (range != null) {
                request.header(HttpHeaders.RANGE, range);
            }
            if (ifRange != null) {
                request.header("If-Range", ifRange);
            }

            HttpResponse<InputStream> response;
            try {
                response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofInputStream());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "The video host interrupted the stream request.");
            } catch (IOException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host could not be reached.");
            }

            if (!isRedirect(response.statusCode())) {
                return response;
            }
            closeUpstream(response.body());
            if (redirectCount >= MAX_STREAM_REDIRECTS) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host redirected too many times.");
            }

            String location = response.headers().firstValue(HttpHeaders.LOCATION)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY, "The video host returned an invalid redirect."));
            try {
                currentUri = currentUri.resolve(location);
            } catch (IllegalArgumentException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host returned an invalid redirect.");
            }
        }
    }

    private static boolean isRedirect(int status) {
        return status == 301 || status == 302 || status == 303 || status == 307 || status == 308;
    }

    private static void validatePublicHttpsUri(URI uri) {
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host redirected to an invalid URL.");
        }
        try {
            for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                        || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                        || address.isMulticastAddress()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY, "The video host redirected to a private network address.");
                }
            }
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host could not be resolved.");
        }
    }

    private static void closeUpstream(InputStream input) {
        try {
            input.close();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The video host stream could not be closed.");
        }
    }

    private static void copyHeader(HttpResponse<?> response, HttpHeaders headers, String name) {
        response.headers().firstValue(name).ifPresent(value -> headers.set(name, value));
    }
}
