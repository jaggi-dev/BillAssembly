package com.billassembly.merchant.application.exceptions;

public class InvalidApiKeyException extends RuntimeException {

    public InvalidApiKeyException() {
        super("The API key is not valid");
    }
}
