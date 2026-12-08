package com.learnsphere.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class YouTubeUtilTest {

    @Test
    void extractsVideoIdsAndBuildsNoCookieEmbedUrl() {
        assertEquals("eIrMbAQSU34", YouTubeUtil.extractVideoId("https://www.youtube.com/watch?v=eIrMbAQSU34"));
        assertEquals("PkZNo7MFNFg", YouTubeUtil.extractVideoId("https://youtu.be/PkZNo7MFNFg"));
        assertEquals("https://www.youtube-nocookie.com/embed/eIrMbAQSU34?rel=0&modestbranding=1",
                YouTubeUtil.toEmbedUrl("https://www.youtube.com/watch?v=eIrMbAQSU34"));
    }

    @Test
    void returnsNullForCreatorSearchLinks() {
        assertNull(YouTubeUtil.extractVideoId("https://www.youtube.com/@Telusko/search?query=JDBC"));
        assertNull(YouTubeUtil.toEmbedUrl("https://www.youtube.com/@Telusko/search?query=JDBC"));
    }
}
