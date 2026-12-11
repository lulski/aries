package com.lulski.aries.shared.exception;

public class NetworkTimeoutException extends RuntimeException {
    public NetworkTimeoutException(Throwable cause) {
        super("Network timeout", cause);
    }
}
