package com.billassembly.merchant.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record VerifyApiKeyRequest(

        @JsonProperty("api_key")
        @NotBlank
        String apiKey
) {
    @Override
    public String toString() {
        return "VerifyApiKeyRequest[hidden]";
    }
}
