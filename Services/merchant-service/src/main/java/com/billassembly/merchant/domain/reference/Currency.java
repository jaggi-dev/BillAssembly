package com.billassembly.merchant.domain.reference;

public enum Currency implements CodedEnum {

    INR("INR", "Indian Rupee", "₹", 2),
    USD("USD", "US Dollar", "$", 2);

    private final String code;
    private final String displayName;
    private final String symbol;
    private final int minorUnit;

    Currency(String code, String displayName, String symbol, int minorUnit) {
        this.code = code;
        this.displayName = displayName;
        this.symbol = symbol;
        this.minorUnit = minorUnit;
    }

    @Override public String code() { return code; }
    public String displayName() { return displayName; }
    public String symbol() { return symbol; }
    public int minorUnit() { return minorUnit; }
}
