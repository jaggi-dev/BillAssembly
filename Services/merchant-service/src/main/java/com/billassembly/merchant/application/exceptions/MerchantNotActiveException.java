package com.billassembly.merchant.application.exceptions;

public class MerchantNotActiveException extends RuntimeException {

    public MerchantNotActiveException(String status) {
        super("The merchant is " + status + ", so keys cannot be created for it");
    }
}
