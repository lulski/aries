package com.lulski.aries.blog.user;

/**
 * Exception class for failed User entity lookup
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
