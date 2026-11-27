package org.example.instagram.config;

/**
 * Wraps persistence and filesystem failures so callers do not depend on JDBC types.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
