package com.learnsphere.model;

/**
 * Supported lesson content formats.
 */
public enum LessonType {
    VIDEO,
    TEXT,
    RESOURCE,
    QUIZ;

    public static LessonType fromString(String value) {
        if (value == null || value.isBlank()) {
            return VIDEO;
        }
        return LessonType.valueOf(value.trim().toUpperCase());
    }
}
