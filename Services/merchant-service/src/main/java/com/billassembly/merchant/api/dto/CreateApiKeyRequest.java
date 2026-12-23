package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.api.validation.EnumCode;
import com.billassembly.merchant.domain.reference.ApiKeyMode;
import com.billassembly.merchant.domain.reference.ApiKeyType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record CreateApiKeyRequest(

        @JsonProperty("type")
        @NotBlank @EnumCode(ApiKeyType.class)
        String type,

        @JsonProperty("mode")
        @NotBlank @EnumCode(ApiKeyMode.class)
        String mode
) {
}
