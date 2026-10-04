package com.cycrilabs.vuestra.validation.constraints;

import java.util.Currency;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsoCurrencyValidator implements ConstraintValidator<IsoCurrency, String> {
    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        try {
            // Currency.getInstance accepts any known code, but only upper case.
            return Currency.getInstance(value).getCurrencyCode().equals(value);
        } catch (final IllegalArgumentException e) {
            return false;
        }
    }
}
