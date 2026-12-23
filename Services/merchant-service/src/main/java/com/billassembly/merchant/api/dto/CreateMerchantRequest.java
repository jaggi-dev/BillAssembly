package com.billassembly.merchant.api.dto;

import com.billassembly.merchant.api.validation.EnumCode;
import com.billassembly.merchant.domain.reference.BusinessType;
import com.billassembly.merchant.domain.reference.Country;
import com.billassembly.merchant.domain.reference.Currency;
import com.billassembly.merchant.domain.reference.MerchantCategoryCode;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateMerchantRequest(

        @JsonProperty("legal_name")
        @NotBlank @Size(max = 200)
        String legalName,

        @JsonProperty("display_name")
        @NotBlank @Size(max = 100)
        String displayName,

        @JsonProperty("business_type")
        @NotBlank @EnumCode(BusinessType.class)
        String businessType,

        @JsonProperty("mcc")
        @NotBlank @EnumCode(MerchantCategoryCode.class)
        String mcc,

        @JsonProperty("pan")
        @NotBlank
        @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$", message = "must be 10 characters like AAACA1234F")
        String pan,

        @JsonProperty("gstin")
        @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$",
                 message = "must be 15 characters like 29AAACA1234F1Z5")
        String gstin,

        @JsonProperty("state_code")
        @Pattern(regexp = "^[0-9]{2}$", message = "must be the 2-digit GST state code, e.g. 29")
        String stateCode,

        @JsonProperty("email")
        @NotBlank @Email @Size(max = 254)
        String email,

        @JsonProperty("phone")
        @Pattern(regexp = "^\\+91[0-9]{10}$", message = "must be +91 followed by 10 digits")
        String phone,

        @JsonProperty("website")
        @Size(max = 255)
        @Pattern(regexp = "^https?://\\S+$", message = "must start with http:// or https://")
        String website,

        @JsonProperty("address")
        @NotNull @Valid
        AddressRequest address,

        @JsonProperty("country")
        @NotBlank @EnumCode(Country.class)
        String country,

        @JsonProperty("default_currency")
        @NotBlank @EnumCode(Currency.class)
        String defaultCurrency
) {
}
