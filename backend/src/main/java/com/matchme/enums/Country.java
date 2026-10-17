package com.matchme.enums;

public enum Country {
    AUSTRIA("Austria"), BELGIUM("Belgium"), BULGARIA("Bulgaria"), CROATIA("Croatia"),
    CYPRUS("Cyprus"), CZECHIA("Czechia"), DENMARK("Denmark"), ESTONIA("Estonia"),
    FINLAND("Finland"), FRANCE("France"), GERMANY("Germany"), GREECE("Greece"),
    HUNGARY("Hungary"), IRELAND("Ireland"), ITALY("Italy"), LATVIA("Latvia"),
    LITHUANIA("Lithuania"), LUXEMBOURG("Luxembourg"), MALTA("Malta"),
    NETHERLANDS("Netherlands"), POLAND("Poland"), PORTUGAL("Portugal"),
    ROMANIA("Romania"), SLOVAKIA("Slovakia"), SLOVENIA("Slovenia"),
    SPAIN("Spain"), SWEDEN("Sweden");

    private final String value;

    Country(String value) { this.value = value; }

    public String getValue() { return value; }
}