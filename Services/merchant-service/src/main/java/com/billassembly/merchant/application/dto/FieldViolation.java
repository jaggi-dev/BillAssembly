package com.billassembly.merchant.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FieldViolation(
        @JsonProperty("field") String field,
        @JsonProperty("code") String code,
        @JsonProperty("message") String message
) {
}
