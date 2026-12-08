package com.learnsphere.exception;

/**
 * Thrown when a requested entity (course, lesson, user, quiz, certificate)
 * cannot be found.
 */
public class ResourceNotFoundException extends LmsException {

    public ResourceNotFoundException(String message) {
        super(message, 404, "NOT_FOUND");
    }
}
