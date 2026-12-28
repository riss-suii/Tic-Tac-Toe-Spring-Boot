package com.svi.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A real date and time written as yyyy-MM-dd HH:mm:ss. */
@Documented
@Constraint(validatedBy = DateTimeConstraintValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDateTime {
    String message() default "invalid date and time";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
