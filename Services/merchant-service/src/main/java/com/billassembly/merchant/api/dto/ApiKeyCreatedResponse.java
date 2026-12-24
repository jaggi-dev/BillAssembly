package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.application.dto.IssuedApiKey;
import com.billassembly.merchant.domain.ApiKey;
import com.billassembly.merchant.domain.ApiKeyIds;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record ApiKeyCreatedResponse(
        @JsonProperty("id") String id,
        @JsonProperty("secret") String secret,
        @JsonProperty("type") String type,
        @JsonProperty("mode") String mode,
        @JsonProperty("last4") String last4,
        @JsonProperty("name") String name,
        @JsonProperty("created_at") Instant createdAt
) {
    public static ApiKeyCreatedResponse from(IssuedApiKey issued) {
        ApiKey apiKey = issued.apiKey();
        return new ApiKeyCreatedResponse(
                ApiKeyIds.format(apiKey.getId()),
                issued.secret(),
                apiKey.getType(),
                apiKey.getMode(),
                apiKey.getLast4(),
                apiKey.getName(),
                apiKey.getCreatedAt());
    }

    @Override
    public String toString() {
        return "ApiKeyCreatedResponse[" + id + "]";
    }
}
