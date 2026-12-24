package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.domain.ApiKey;
import com.billassembly.merchant.domain.ApiKeyIds;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record ApiKeySummaryResponse(
        @JsonProperty("id") String id,
        @JsonProperty("type") String type,
        @JsonProperty("mode") String mode,
        @JsonProperty("prefix") String prefix,
        @JsonProperty("last4") String last4,
        @JsonProperty("name") String name,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("revoked_at") Instant revokedAt
) {
    public static ApiKeySummaryResponse from(ApiKey apiKey) {
        return new ApiKeySummaryResponse(
                ApiKeyIds.format(apiKey.getId()),
                apiKey.getType(),
                apiKey.getMode(),
                apiKey.getPrefix(),
                apiKey.getLast4(),
                apiKey.getName(),
                apiKey.getCreatedAt(),
                apiKey.getRevokedAt());
    }
}
