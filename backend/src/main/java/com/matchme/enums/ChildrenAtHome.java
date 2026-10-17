package com.matchme.enums;

public enum ChildrenAtHome {
    NONE("none"), OLDER_ONLY("older_only"), YOUNG_CHILDREN("young_children");

    private final String value;

    ChildrenAtHome(String value) { this.value = value; }

    public String getValue() { return value; }
}