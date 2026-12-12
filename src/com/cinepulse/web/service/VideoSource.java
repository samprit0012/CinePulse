package com.cinepulse.web.service;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

public final class VideoSource {
    private static final Pattern YOUTUBE_ID = Pattern.compile("[A-Za-z0-9_-]{11}");

    private VideoSource() {
    }

    public static boolean isYouTubeHost(String url) {
        URI uri = parseUri(url);
        if (uri == null || uri.getHost() == null) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return host.equals("youtube.com")
                || host.equals("www.youtube.com")
                || host.equals("m.youtube.com")
                || host.equals("youtu.be");
    }

    public static String youtubeVideoId(String url) {
        URI uri = parseUri(url);
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null || uri.getUserInfo() != null
                || (uri.getPort() != -1 && uri.getPort() != 443)) {
            return null;
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);
        String id = null;
        if (host.equals("youtu.be")) {
            id = firstPathSegment(uri.getPath());
        } else if (host.equals("youtube.com") || host.equals("www.youtube.com")
                || host.equals("m.youtube.com")) {
            String path = uri.getPath();
            if ("/watch".equals(path)) {
                id = queryParameter(uri.getRawQuery(), "v");
            } else if (path != null && (path.startsWith("/embed/")
                    || path.startsWith("/shorts/") || path.startsWith("/live/"))) {
                id = firstPathSegment(path.substring(path.indexOf('/', 1) + 1));
            }
        }
        return id != null && YOUTUBE_ID.matcher(id).matches() ? id : null;
    }

    private static URI parseUri(String value) {
        try {
            return URI.create(value.trim());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return null;
        }
    }

    private static String firstPathSegment(String path) {
        if (path == null) {
            return null;
        }
        String normalized = path.startsWith("/") ? path.substring(1) : path;
        int slash = normalized.indexOf('/');
        return slash < 0 ? normalized : normalized.substring(0, slash);
    }

    private static String queryParameter(String query, String name) {
        if (query == null) {
            return null;
        }
        for (String parameter : query.split("&")) {
            int separator = parameter.indexOf('=');
            if (separator > 0 && name.equals(parameter.substring(0, separator))) {
                try {
                    return URLDecoder.decode(parameter.substring(separator + 1), StandardCharsets.UTF_8);
                } catch (IllegalArgumentException exception) {
                    return null;
                }
            }
        }
        return null;
    }
}
