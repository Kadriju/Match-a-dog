package com.matchme.enums;

public enum LivingSpace {
    APARTMENT("apartment"), HOUSE("house");

    private final String value;

    LivingSpace(String value) { this.value = value; }

    public String getValue() { return value; }
}