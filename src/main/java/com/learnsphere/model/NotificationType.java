package com.learnsphere.model;

/**
 * Categorization of user notifications for UI icon rendering and filtering.
 */
public enum NotificationType {
    ENROLLMENT,
    GRADE,
    COURSE,
    BADGE,
    DISCUSSION,
    SYSTEM;

    public static NotificationType fromString(String value) {
        if (value == null || value.isBlank()) {
            return SYSTEM;
        }
        return NotificationType.valueOf(value.trim().toUpperCase());
    }
}
