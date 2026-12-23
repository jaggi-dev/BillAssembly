package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.domain.Merchant;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public record MerchantSummaryResponse(
        @JsonProperty("id") UUID id,
        @JsonProperty("merchant_code") String merchantCode,
        @JsonProperty("legal_name") String legalName,
        @JsonProperty("display_name") String displayName,
        @JsonProperty("status") String status,
        @JsonProperty("created_at") Instant createdAt
) {
    public static MerchantSummaryResponse from(Merchant merchant) {
        return new MerchantSummaryResponse(
                merchant.getId(),
                merchant.getMerchantCode(),
                merchant.getLegalName(),
                merchant.getDisplayName(),
                merchant.getStatus(),
                merchant.getCreatedAt());
    }
}
