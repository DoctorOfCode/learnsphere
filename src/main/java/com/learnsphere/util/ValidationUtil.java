package com.learnsphere.util;

import com.learnsphere.exception.ValidationException;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Input validation, normalization, and slug generation utilities.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PASSWORD_COMPLEXITY =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,72}$");

    private ValidationUtil() {
    }

    public static String requireNonBlank(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.", Map.of(fieldName, "This field is required."));
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(fieldName + " exceeds maximum length of " + maxLength + " characters.",
                    Map.of(fieldName, "Must be at most " + maxLength + " characters."));
        }
        return trimmed;
    }

    public static String validateEmail(String email) {
        String normalized = requireNonBlank(email, "email", 180).toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new ValidationException("Please provide a valid email address.",
                    Map.of("email", "Invalid email format."));
        }
        return normalized;
    }

    public static void validatePasswordStrength(String password) {
        if (password == null || !PASSWORD_COMPLEXITY.matcher(password).matches()) {
            throw new ValidationException(
                    "Password must be 8–72 characters and include both letters and numbers.",
                    Map.of("password", "Use 8+ characters with letters and numbers."));
        }
    }

    public static boolean isSafeHttpUrl(String url) {
        if (url == null || url.isBlank()) {
            return true;
        }
        String trimmed = url.trim();
        if (trimmed.startsWith("/")) {
            return !trimmed.startsWith("//");
        }
        try {
            URI uri = URI.create(trimmed);
            String scheme = uri.getScheme();
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public static int parseIntInRange(String raw, int defaultValue, int min, int max) {
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            int parsed = Integer.parseInt(raw.trim());
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static long parsePositiveLong(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException("Missing identifier: " + fieldName);
        }
        try {
            long value = Long.parseLong(raw.trim());
            if (value <= 0) {
                throw new ValidationException("Invalid identifier: " + fieldName);
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new ValidationException("Invalid numeric identifier: " + fieldName);
        }
    }

    public static String toSlug(String title) {
        if (title == null || title.isBlank()) {
            return "course-" + System.currentTimeMillis();
        }
        String slug = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return slug.isEmpty() ? "course-" + System.currentTimeMillis() : slug;
    }

    public static Map<String, String> newFieldErrorMap() {
        return new LinkedHashMap<>();
    }
}
