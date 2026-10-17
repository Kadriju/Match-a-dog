package com.matchme.enums;

public enum OtherPets {
    NONE("none"), CATS("cats"), DOGS("dogs"), CATS_AND_DOGS("cats_and_dogs");

    private final String value;

    OtherPets(String value) { this.value = value; }

    public String getValue() { return value; }
}
