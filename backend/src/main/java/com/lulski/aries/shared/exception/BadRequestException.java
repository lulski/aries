package com.lulski.aries.shared.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super("invalid request: " + message);
    }
}