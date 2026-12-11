package com.example.project_web_real_estate.exception.old_password;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = OldPasswordValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidOldPassword {
    String message() default "M?t kh?u c? không ?úng";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
