package com.matchme.enums;

public enum Temperament {
    CALM("calm"), FRIENDLY("friendly"), SHY("shy"), INDEPENDENT("independent"),
    PROTECTIVE("protective"), UNKNOWN("unknown");

    private final String value;

    Temperament(String value) { this.value = value; }

    public String getValue() { return value; }
}
