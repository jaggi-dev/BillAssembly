package com.billassembly.merchant.application.exceptions;

public class MerchantNotFoundException extends RuntimeException {

    public MerchantNotFoundException() {
        super("No merchant exists with this id");
    }
}
