package com.lulski.aries.blog.shared.util;

public enum ResponseStatus {
    SUCCESS("success"),
    FAILED("failed");

    private final String value;

    ResponseStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
