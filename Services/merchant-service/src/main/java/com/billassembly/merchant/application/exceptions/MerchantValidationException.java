package com.billassembly.merchant.application.exceptions;

import com.billassembly.merchant.application.dto.FieldViolation;

import java.util.List;

public class MerchantValidationException extends RuntimeException {

    private final String code;
    private final List<FieldViolation> violations;

    public MerchantValidationException(String code, List<FieldViolation> violations) {
        super(code);
        this.code = code;
        this.violations = List.copyOf(violations);
    }

    public String code() { return code; }
    public List<FieldViolation> violations() { return violations; }
}
