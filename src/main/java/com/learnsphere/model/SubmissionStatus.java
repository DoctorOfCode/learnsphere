package com.learnsphere.model;

/**
 * Assignment submission review status.
 */
public enum SubmissionStatus {
    SUBMITTED,
    GRADED,
    RETURNED;

    public static SubmissionStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return SUBMITTED;
        }
        return SubmissionStatus.valueOf(value.trim().toUpperCase());
    }
}
