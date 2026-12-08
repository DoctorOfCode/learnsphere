package com.learnsphere.exception;

/**
 * Root runtime exception for all LearnSphere domain, validation,
 * security, and persistence failures. Carries an HTTP status code and
 * a machine-readable error code for centralized error rendering.
 */
public class LmsException extends RuntimeException {

    private final int httpStatus;
    private final String errorCode;

    public LmsException(String message) {
        this(message, 500, "LMS_INTERNAL_ERROR", null);
    }

    public LmsException(String message, Throwable cause) {
        this(message, 500, "LMS_INTERNAL_ERROR", cause);
    }

    public LmsException(String message, int httpStatus, String errorCode) {
        this(message, httpStatus, errorCode, null);
    }

    public LmsException(String message, int httpStatus, String errorCode, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
