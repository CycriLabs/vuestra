package com.cycrilabs.vuestra.accounting.api.categories.control;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import com.cycrilabs.vuestra.accounting.api.categories.entity.Icon;

public class ValidIconValidator implements ConstraintValidator<ValidIcon, String> {
    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Use @NotNull for null check
        }
        try {
            Icon.fromValue(value);
            return true;
        } catch (final IllegalArgumentException e) {
            return false;
        }
    }
}
