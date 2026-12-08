package com.learnsphere.model;

/**
 * Difficulty classification for LearnSphere courses.
 */
public enum CourseLevel {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String label;

    CourseLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static CourseLevel fromString(String value) {
        if (value == null || value.isBlank()) {
            return BEGINNER;
        }
        return CourseLevel.valueOf(value.trim().toUpperCase());
    }
}
