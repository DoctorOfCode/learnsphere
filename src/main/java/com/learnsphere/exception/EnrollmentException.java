package com.learnsphere.exception;

/**
 * Thrown when an enrollment operation cannot be completed (e.g., duplicate
 * enrollment, unpublished course, or full seat capacity).
 */
public class EnrollmentException extends LmsException {

    public EnrollmentException(String message) {
        super(message, 409, "ENROLLMENT_CONFLICT");
    }

    public EnrollmentException(String message, int httpStatus) {
        super(message, httpStatus, "ENROLLMENT_ERROR");
    }
}
