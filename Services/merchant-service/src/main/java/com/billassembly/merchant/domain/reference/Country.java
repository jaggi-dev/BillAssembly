package com.billassembly.merchant.domain.reference;

public enum Country implements CodedEnum {

    IN("IN", "India", "+91", true),
    US("US", "United States", "+1", false);

    private final String code;
    private final String displayName;
    private final String dialCode;
    private final boolean active;

    Country(String code, String displayName, String dialCode, boolean active) {
        this.code = code;
        this.displayName = displayName;
        this.dialCode = dialCode;
        this.active = active;
    }

    @Override public String code() { return code; }
    @Override public boolean active() { return active; }
    public String displayName() { return displayName; }
    public String dialCode() { return dialCode; }
}
