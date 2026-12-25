package com.lulski.aries.blog.shared.exception;

public class NetworkTimeoutException extends RuntimeException {
    public NetworkTimeoutException(Throwable cause) {
        super("Network timeout", cause);
    }
}
