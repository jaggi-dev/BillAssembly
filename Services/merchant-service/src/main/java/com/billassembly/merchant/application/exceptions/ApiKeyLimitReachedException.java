package com.billassembly.merchant.application.exceptions;

public class ApiKeyLimitReachedException extends RuntimeException {

    public ApiKeyLimitReachedException(int limit) {
        super("The merchant already has " + limit + " keys that are not revoked");
    }
}
