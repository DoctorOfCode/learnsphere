package com.learnsphere.util;

/**
 * XSS escaping and safe HTML rendering utilities for user-supplied text.
 */
public final class HtmlUtils {

    private HtmlUtils() {
    }

    /**
     * Escapes HTML meta-characters to neutralize XSS payloads in text and attributes.
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#x27;");
                case '/' -> sb.append("&#x2F;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Escapes user text and converts basic markdown headings/lists/paragraphs into
     * safe HTML without allowing raw script/HTML injection.
     */
    public static String renderSafeLessonNotes(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }
        String escaped = escapeHtml(rawText);
        String[] lines = escaped.split("\\r?\\n");
        StringBuilder html = new StringBuilder();
        boolean inList = false;
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("# ")) {
                if (inList) {
                    html.append("</ul>");
                    inList = false;
                }
                html.append("<h4>").append(trimmed.substring(2)).append("</h4>");
            } else if (trimmed.startsWith("- ")) {
                if (!inList) {
                    html.append("<ul class=\"mb-3\">");
                    inList = true;
                }
                html.append("<li>").append(trimmed.substring(2)).append("</li>");
            } else if (trimmed.isEmpty()) {
                if (inList) {
                    html.append("</ul>");
                    inList = false;
                }
            } else {
                if (inList) {
                    html.append("</ul>");
                    inList = false;
                }
                html.append("<p>").append(trimmed).append("</p>");
            }
        }
        if (inList) {
            html.append("</ul>");
        }
        return html.toString();
    }
}
