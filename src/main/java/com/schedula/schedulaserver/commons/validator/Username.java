package com.schedula.schedulaserver.commons.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = UsernameValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {
    String message() default "Username must start with a letter and be 3–16 characters long. Only letters, numbers, ., _, - are allowed.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
