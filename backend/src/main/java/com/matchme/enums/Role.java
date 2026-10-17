package com.matchme.enums;

public enum Role {
    ADOPTER("adopter"), DOG("dog");

    private final String value;

    Role(String value) { this.value = value; }

    public String getValue() { return value; }
}