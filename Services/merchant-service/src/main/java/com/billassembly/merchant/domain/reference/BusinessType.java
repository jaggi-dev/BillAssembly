package com.billassembly.merchant.domain.reference;

public enum BusinessType implements CodedEnum {

    INDIVIDUAL("individual", "Individual"),
    PROPRIETORSHIP("proprietorship", "Sole Proprietorship"),
    PARTNERSHIP("partnership", "Partnership Firm"),
    LLP("llp", "Limited Liability Partnership"),
    PRIVATE_LIMITED("private_limited", "Private Limited Company"),
    PUBLIC_LIMITED("public_limited", "Public Limited Company"),
    TRUST("trust", "Trust"),
    SOCIETY("society", "Society");

    private final String code;
    private final String displayName;

    BusinessType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    @Override public String code() { return code; }
    public String displayName() { return displayName; }
}
