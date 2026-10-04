package com.cycrilabs.vuestra.validation.constraints;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates an ISIN (ISO 6166): a two-letter country code, nine alphanumeric characters and a
 * check digit calculated with the Luhn algorithm over the digits of the code, where letters
 * count as two-digit numbers ({@code A = 10} to {@code Z = 35}).
 */
public class IsinValidator implements ConstraintValidator<Isin, String> {
    private static final Pattern FORMAT = Pattern.compile("[A-Z]{2}[A-Z0-9]{9}[0-9]");

    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return true;
        }
        return FORMAT.matcher(value).matches() && hasValidCheckDigit(value);
    }

    private static boolean hasValidCheckDigit(final String isin) {
        final StringBuilder digits = new StringBuilder();
        for (final char character : isin.toCharArray()) {
            digits.append(Character.digit(character, 36));
        }
        int sum = 0;
        boolean doubled = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';
            if (doubled) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubled = !doubled;
        }
        return sum % 10 == 0;
    }
}
