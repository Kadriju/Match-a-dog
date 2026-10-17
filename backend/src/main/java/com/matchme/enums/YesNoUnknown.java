package com.matchme.enums;

public enum YesNoUnknown {
    YES("yes"), NO("no"), UNKNOWN("unknown");

    private final String value;

    YesNoUnknown(String value) { this.value = value; }

    public String getValue() { return value; }
}
