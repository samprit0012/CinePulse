package com.cinepulse.web.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VideoSourceTest {
    @Test
    void extractsVideoIdsFromSupportedYouTubeLinks() {
        assertEquals("A2ex6qNcU0U", VideoSource.youtubeVideoId(
                "https://www.youtube.com/watch?v=A2ex6qNcU0U&t=10"));
        assertEquals("lhpbPD5xDU0", VideoSource.youtubeVideoId(
                "https://youtu.be/lhpbPD5xDU0?feature=shared"));
        assertEquals("sz818hlgj-E", VideoSource.youtubeVideoId(
                "https://m.youtube.com/shorts/sz818hlgj-E"));
        assertEquals("A2ex6qNcU0U", VideoSource.youtubeVideoId(
                "https://www.youtube.com/embed/A2ex6qNcU0U"));
    }

    @Test
    void rejectsNonYouTubeHostsAndInvalidYouTubeLinks() {
        assertFalse(VideoSource.isYouTubeHost("https://youtube.com.example.org/watch?v=A2ex6qNcU0U"));
        assertNull(VideoSource.youtubeVideoId("https://www.youtube.com/watch?v=not-a-video-id"));
        assertNull(VideoSource.youtubeVideoId("http://www.youtube.com/watch?v=A2ex6qNcU0U"));
        assertNull(VideoSource.youtubeVideoId("https://user@www.youtube.com/watch?v=A2ex6qNcU0U"));
        assertNull(VideoSource.youtubeVideoId("https://www.youtube.com:8443/watch?v=A2ex6qNcU0U"));
    }

    @Test
    void recognizesOnlyYouTubeHosts() {
        assertTrue(VideoSource.isYouTubeHost("https://youtu.be/A2ex6qNcU0U"));
        assertFalse(VideoSource.isYouTubeHost("https://youtube.com.example.org/watch?v=A2ex6qNcU0U"));
    }
}
