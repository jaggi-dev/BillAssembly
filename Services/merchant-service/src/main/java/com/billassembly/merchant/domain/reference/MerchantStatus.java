package com.billassembly.merchant.domain.reference;

public enum MerchantStatus implements CodedEnum {

    ACTIVE("active", true, false),
    SUSPENDED("suspended", false, false),
    CLOSED("closed", false, true);

    private final String code;
    private final boolean canTransact;
    private final boolean isFinal;

    MerchantStatus(String code, boolean canTransact, boolean isFinal) {
        this.code = code;
        this.canTransact = canTransact;
        this.isFinal = isFinal;
    }

    @Override public String code() { return code; }
    public boolean canTransact() { return canTransact; }
    public boolean isFinal() { return isFinal; }
}
