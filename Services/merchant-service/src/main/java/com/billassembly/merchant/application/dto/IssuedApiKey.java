package com.billassembly.merchant.application.dto;

import com.billassembly.merchant.domain.ApiKey;

public record IssuedApiKey(ApiKey apiKey, String secret) {

    @Override
    public String toString() {
        return "IssuedApiKey[" + apiKey.getPrefix() + "..." + apiKey.getLast4() + "]";
    }
}
