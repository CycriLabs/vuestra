package com.cycrilabs.vuestra.validation.constraints;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class HexCodeValidator implements ConstraintValidator<HexCode, String> {
    private static final String HEX_PATTERN = "^#(?:[0-9a-fA-F]{3}){1,2}$";

    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        return value.matches(HEX_PATTERN);
    }
}
