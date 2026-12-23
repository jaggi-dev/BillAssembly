package com.billassembly.merchant.domain.reference;

public enum ApiKeyMode implements CodedEnum {

    TEST("test"),
    LIVE("live");

    private final String code;

    ApiKeyMode(String code) {
        this.code = code;
    }

    @Override public String code() { return code; }
}
