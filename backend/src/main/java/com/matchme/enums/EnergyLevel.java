package com.matchme.enums;

public enum EnergyLevel {
    LOW("low"), MEDIUM("medium"), HIGH("high"), UNKNOWN("unknown");

    private final String value;

    EnergyLevel(String value) { this.value = value; }

    public String getValue() { return value; }
}