package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.domain.ApiKeyIds;
import com.billassembly.merchant.infrastructure.persistence.ApiKeyLookup;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record ApiKeyVerifiedResponse(
        @JsonProperty("merchant_id") UUID merchantId,
        @JsonProperty("mode") String mode,
        @JsonProperty("key_type") String keyType,
        @JsonProperty("key_id") String keyId
) {
    public static ApiKeyVerifiedResponse from(ApiKeyLookup key) {
        return new ApiKeyVerifiedResponse(
                key.merchantId(),
                key.mode(),
                key.type(),
                ApiKeyIds.format(key.keyId()));
    }
}
