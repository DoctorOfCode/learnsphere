package com.learnsphere.exception;

/**
 * Thrown when authentication fails, a session is invalid, or a user
 * lacks the required role/permissions for a requested resource.
 */
public class AuthenticationException extends LmsException {

    public AuthenticationException(String message) {
        super(message, 401, "AUTH_FAILED");
    }

    public AuthenticationException(String message, int httpStatus) {
        super(message, httpStatus, httpStatus == 403 ? "FORBIDDEN" : "AUTH_FAILED");
    }
}
