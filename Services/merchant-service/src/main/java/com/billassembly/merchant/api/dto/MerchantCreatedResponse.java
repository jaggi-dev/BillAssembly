package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.domain.Merchant;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public record MerchantCreatedResponse(
        @JsonProperty("id") UUID id,
        @JsonProperty("merchant_code") String merchantCode,
        @JsonProperty("status") String status,
        @JsonProperty("created_at") Instant createdAt
) {
    public static MerchantCreatedResponse from(Merchant merchant) {
        return new MerchantCreatedResponse(
                merchant.getId(),
                merchant.getMerchantCode(),
                merchant.getStatus(),
                merchant.getCreatedAt());
    }
}
