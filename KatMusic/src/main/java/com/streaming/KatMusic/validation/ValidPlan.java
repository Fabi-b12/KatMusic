package com.streaming.KatMusic.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPlanValidator.class)
@Documented
public @interface ValidPlan {
    String message() default "El plan debe ser Free, Premium o VIP";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
