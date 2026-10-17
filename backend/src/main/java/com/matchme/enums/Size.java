package com.matchme.enums;

public enum Size {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large");

    private final String value;

    Size(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
