package com.matchme.enums;

public enum ExperienceLevel {
    FIRST_DOG("first_dog"), SOME("some"), EXPERIENCED("experienced");

    private final String value;

    ExperienceLevel(String value) { this.value = value; }

    public String getValue() { return value; }
}