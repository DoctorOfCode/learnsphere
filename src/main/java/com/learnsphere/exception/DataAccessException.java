package com.learnsphere.exception;

/**
 * Wraps low-level JDBC {@link java.sql.SQLException} failures inside the
 * DAO layer without leaking SQL details to callers.
 */
public class DataAccessException extends LmsException {

    public DataAccessException(String message, Throwable cause) {
        super(message, 500, "DATA_ACCESS_ERROR", cause);
    }

    public DataAccessException(String message) {
        super(message, 500, "DATA_ACCESS_ERROR");
    }
}
