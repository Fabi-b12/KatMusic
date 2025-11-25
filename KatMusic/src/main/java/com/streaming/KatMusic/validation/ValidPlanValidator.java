package com.streaming.KatMusic.validation;

import java.util.Set;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidPlanValidator implements ConstraintValidator<ValidPlan, String> {

    private static final Set<String> VALID_PLANS = Set.of("Free", "Premium", "VIP");

    @Override
    public void initialize(ValidPlan constraintAnnotation) {
    }

    @Override
    public boolean isValid(String plan, ConstraintValidatorContext context) {
        return plan == null || VALID_PLANS.contains(plan);
    }
}
