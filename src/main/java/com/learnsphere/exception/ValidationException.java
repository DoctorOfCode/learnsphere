package com.learnsphere.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown when user-supplied input violates domain or schema validation rules.
 * Supports optional field-level error messages for form feedback.
 */
public class ValidationException extends LmsException {

    private final Map<String, String> fieldErrors;

    public ValidationException(String message) {
        super(message, 400, "VALIDATION_ERROR");
        this.fieldErrors = Collections.emptyMap();
    }

    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(message, 400, "VALIDATION_ERROR");
        this.fieldErrors = fieldErrors == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
