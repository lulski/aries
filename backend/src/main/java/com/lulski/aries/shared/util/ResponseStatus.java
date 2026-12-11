package com.lulski.aries.shared.util;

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
