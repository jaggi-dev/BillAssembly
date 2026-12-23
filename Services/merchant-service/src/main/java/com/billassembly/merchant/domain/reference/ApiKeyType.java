package com.billassembly.merchant.domain.reference;

public enum ApiKeyType implements CodedEnum {

    SECRET("secret", "sk"),
    PUBLISHABLE("publishable", "pk");

    private final String code;
    private final String shortCode;

    ApiKeyType(String code, String shortCode) {
        this.code = code;
        this.shortCode = shortCode;
    }

    @Override public String code() { return code; }
    public String shortCode() { return shortCode; }
}
