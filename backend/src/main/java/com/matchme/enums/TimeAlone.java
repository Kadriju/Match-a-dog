package com.matchme.enums;

public enum TimeAlone {
    SHORT("short"), MEDIUM("medium"), LONG("long"), UNKNOWN("unknown");

    private final String value;

    TimeAlone(String value) { this.value = value; }

    public String getValue() { return value; }
}