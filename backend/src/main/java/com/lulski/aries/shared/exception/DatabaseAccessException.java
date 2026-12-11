package com.lulski.aries.shared.exception;

public class DatabaseAccessException extends RuntimeException {
    public DatabaseAccessException(Throwable cause) {
        super("Database error", cause);
    }
}
