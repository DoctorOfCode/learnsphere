package com.learnsphere.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class HtmlUtilsTest {

    @Test
    void escapesXssPayloads() {
        String raw = "<script>alert('xss')</script>";
        String escaped = HtmlUtils.escapeHtml(raw);
        assertFalse(escaped.contains("<script>"));
        assertTrue(escaped.contains("&lt;script&gt;"));
        assertTrue(escaped.contains("&#x27;xss&#x27;"));
    }

    @Test
    void rendersSafeLessonNotesWithoutAllowingRawHtml() {
        String notes = "# Title\n- Point <script>bad()</script>\nParagraph text.";
        String rendered = HtmlUtils.renderSafeLessonNotes(notes);
        assertTrue(rendered.contains("<h4>Title</h4>"));
        assertTrue(rendered.contains("<li>Point &lt;script&gt;bad()&lt;&#x2F;script&gt;</li>"));
        assertTrue(rendered.contains("<p>Paragraph text.</p>"));
    }
}
