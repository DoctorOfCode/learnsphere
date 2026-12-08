package com.learnsphere.model;

/**
 * Student enrollment lifecycle status.
 */
public enum EnrollmentStatus {
    ACTIVE,
    COMPLETED,
    DROPPED;

    public static EnrollmentStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return ACTIVE;
        }
        return EnrollmentStatus.valueOf(value.trim().toUpperCase());
    }
}
