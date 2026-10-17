package com.matchme.enums;

public enum AgeGroup {
    AGE_0_1("0_1"), AGE_2_5("2_5"), AGE_6_PLUS("6_plus");

    private final String value;

    AgeGroup(String value) { this.value = value; }

    public String getValue() { return value; }
}