package com.matchme.enums;

public enum AdoptionStatus {
    AVAILABLE("available"),
    PENDING("pending"),
    ADOPTED("adopted");

    private final String value;

    AdoptionStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
