package com.example.project_web_real_estate.exception.repassword;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PasswordMatchValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordMatch {
    String message() default "M?t kh?u không kh?p";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
