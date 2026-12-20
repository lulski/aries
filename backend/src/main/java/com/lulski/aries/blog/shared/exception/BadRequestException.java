package com.lulski.aries.blog.shared.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super("invalid request: " + message);
    }
}