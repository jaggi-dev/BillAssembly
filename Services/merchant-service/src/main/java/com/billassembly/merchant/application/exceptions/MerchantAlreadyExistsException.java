package com.billassembly.merchant.application.exceptions;

public class MerchantAlreadyExistsException extends RuntimeException {

    private final String field;

    public MerchantAlreadyExistsException(String field) {
        super("A merchant with this " + field + " already exists");
        this.field = field;
    }

    public String field() { return field; }
}
