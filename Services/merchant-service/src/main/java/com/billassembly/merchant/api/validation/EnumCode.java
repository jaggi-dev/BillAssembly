package com.billassembly.merchant.api.validation;

import com.billassembly.merchant.domain.reference.CodedEnum;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = EnumCodeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface EnumCode {

    Class<? extends Enum<?>> value();

    String message() default "must be one of: {allowed}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
