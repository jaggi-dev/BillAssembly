package com.billassembly.merchant.application.exceptions;

public class ApiKeyNotFoundException extends RuntimeException {

    public ApiKeyNotFoundException() {
        super("No API key exists with this id for this merchant");
    }
}
