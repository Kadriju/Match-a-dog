package com.matchme.enums;

public enum TrueFalseUnknown {
    TRUE("true"), FALSE("false"), UNKNOWN("unknown");

    private final String value;

    TrueFalseUnknown(String value) { this.value = value; }

    public String getValue() { return value; }
}
