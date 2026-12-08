package com.learnsphere.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts YouTube video identifiers and builds privacy-enhanced embed URLs.
 * Gracefully handles creator channel search links when a direct video ID is not supplied.
 */
public final class YouTubeUtil {

    private static final Pattern YT_VIDEO_PATTERN = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})");

    private YouTubeUtil() {
    }

    /**
     * Extracts an 11-character YouTube video ID from a standard YouTube URL, or returns {@code null}.
     */
    public static String extractVideoId(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        Matcher matcher = YT_VIDEO_PATTERN.matcher(url.trim());
        return matcher.find() ? matcher.group(1) : null;
    }

    /**
     * Converts a watch/short/embed YouTube URL into a safe {@code youtube-nocookie.com/embed/...} URL.
     * Returns {@code null} when the URL is a channel search URL rather than a direct video.
     */
    public static String toEmbedUrl(String url) {
        String videoId = extractVideoId(url);
        if (videoId == null) {
            return null;
        }
        return "https://www.youtube-nocookie.com/embed/" + videoId + "?rel=0&modestbranding=1";
    }
}
