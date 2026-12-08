package com.learnsphere.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.util.CsvExportUtil;
import com.learnsphere.util.RateLimiter;
import org.junit.jupiter.api.Test;

class SecurityHardeningTest {

    @Test
    void blocksOpenRedirectsAndBackslashTricks() {
        assertTrue(AuthServlet.isSafeLocalRedirect("/student/dashboard", ""));
        assertTrue(AuthServlet.isSafeLocalRedirect("/learnsphere/course?id=1", "/learnsphere"));
        assertFalse(AuthServlet.isSafeLocalRedirect("//evil.com", ""));
        assertFalse(AuthServlet.isSafeLocalRedirect("/\\evil.com", ""));
        assertFalse(AuthServlet.isSafeLocalRedirect("https://evil.com", ""));
        assertFalse(AuthServlet.isSafeLocalRedirect("/learnsphere//evil.com", "/learnsphere"));
    }

    @Test
    void enforcesRateLimitPerWindow() {
        RateLimiter limiter = new RateLimiter(3, 60);
        assertTrue(limiter.allow("ip1"));
        assertTrue(limiter.allow("ip1"));
        assertTrue(limiter.allow("ip1"));
        assertFalse(limiter.allow("ip1"));
        assertTrue(limiter.allow("ip2"));
    }

    @Test
    void neutralizesLeadingWhitespaceAndTabCsvFormulaPayloads() {
        assertEquals("\"' =CMD()\"", CsvExportUtil.escapeCell(" =CMD()"));
        assertEquals("\"'\t+1\"", CsvExportUtil.escapeCell("\t+1"));
    }
}
