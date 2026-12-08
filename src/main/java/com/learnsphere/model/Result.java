package com.learnsphere.model;

import java.util.Collections;
import java.util.Map;

/**
 * Generic service and JSON API response envelope encapsulating success state,
 * typed payload, human-readable message, and optional validation errors.
 *
 * @param <T> payload type
 */
public final class Result<T> {

    private final boolean success;
    private final T data;
    private final String message;
    private final String errorCode;
    private final Map<String, String> fieldErrors;

    private Result(boolean success, T data, String message, String errorCode, Map<String, String> fieldErrors) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.errorCode = errorCode;
        this.fieldErrors = fieldErrors == null ? Collections.emptyMap() : fieldErrors;
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(true, data, "OK", null, null);
    }

    public static <T> Result<T> ok(T data, String message) {
        return new Result<>(true, data, message, null, null);
    }

    public static <T> Result<T> fail(String message, String errorCode) {
        return new Result<>(false, null, message, errorCode, null);
    }

    public static <T> Result<T> fail(String message, String errorCode, Map<String, String> fieldErrors) {
        return new Result<>(false, null, message, errorCode, fieldErrors);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
