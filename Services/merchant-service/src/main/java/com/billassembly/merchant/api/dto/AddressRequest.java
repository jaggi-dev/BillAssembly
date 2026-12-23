package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.api.validation.EnumCode;
import com.billassembly.merchant.domain.reference.IndianState;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(

        @JsonProperty("line1")
        @NotBlank @Size(max = 200)
        String line1,

        @JsonProperty("line2")
        @Size(max = 200)
        String line2,

        @JsonProperty("city")
        @NotBlank @Size(max = 100)
        String city,

        @JsonProperty("state")
        @NotBlank @EnumCode(IndianState.class)
        String state,

        @JsonProperty("postal_code")
        @NotBlank
        @Pattern(regexp = "^[1-9][0-9]{5}$", message = "must be a 6-digit PIN code")
        String postalCode
) {
}
