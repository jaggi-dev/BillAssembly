package com.billassembly.merchant.api.validation;

import com.billassembly.merchant.domain.reference.CodedEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class EnumCodeValidator implements ConstraintValidator<EnumCode, String> {

    private Set<String> activeCodes;
    private String allowed;

    @Override
    public void initialize(EnumCode annotation) {
        Class<? extends Enum<?>> type = annotation.value();
        if (!CodedEnum.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException(type.getName() + " must implement CodedEnum");
        }
        activeCodes = Arrays.stream(type.getEnumConstants())
                .map(CodedEnum.class::cast)
                .filter(CodedEnum::active)
                .map(CodedEnum::code)
                .collect(Collectors.toUnmodifiableSet());
        allowed = CodedEnum.activeCodes(type);
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || activeCodes.contains(value)) {
            return true;
        }
        context.unwrap(HibernateConstraintValidatorContext.class)
                .addMessageParameter("allowed", allowed);
        return false;
    }
}
