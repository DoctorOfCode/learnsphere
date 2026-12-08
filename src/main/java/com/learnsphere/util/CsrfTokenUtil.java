package com.learnsphere.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Generates and verifies per-session synchronizer CSRF tokens in constant time.
 */
public final class CsrfTokenUtil {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private CsrfTokenUtil() {
    }

    public static String getOrCreateToken(HttpSession session) {
        Object existing = session.getAttribute(SESSION_ATTR);
        if (existing instanceof String token && !token.isBlank()) {
            return token;
        }
        String generated = PasswordUtil.generateSecureToken(32);
        session.setAttribute(SESSION_ATTR, generated);
        return generated;
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expectedObj = session.getAttribute(SESSION_ATTR);
        if (!(expectedObj instanceof String expected) || expected.isBlank()) {
            return false;
        }
        String candidate = request.getHeader(HEADER_NAME);
        if (candidate == null || candidate.isBlank()) {
            candidate = request.getParameter(PARAM_NAME);
        }
        if (candidate == null || candidate.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                candidate.getBytes(StandardCharsets.UTF_8));
    }
}
