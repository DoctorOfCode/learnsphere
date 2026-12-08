package com.learnsphere.model;

/**
 * Lifecycle publication state for courses.
 */
public enum CourseStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED;

    public static CourseStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return DRAFT;
        }
        return CourseStatus.valueOf(value.trim().toUpperCase());
    }
}
