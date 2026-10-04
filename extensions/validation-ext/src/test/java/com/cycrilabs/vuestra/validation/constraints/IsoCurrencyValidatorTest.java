package com.cycrilabs.vuestra.validation.constraints;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import lombok.Getter;
import lombok.Setter;

import org.junit.jupiter.api.Test;

class IsoCurrencyValidatorTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Getter
    @Setter
    public static class TestModel {
        @IsoCurrency
        private String currency;

        public TestModel(final String currency) {
            this.currency = currency;
        }
    }

    private int violations(final String currency) {
        final Set<ConstraintViolation<TestModel>> violations =
                validator.validate(new TestModel(currency));
        return violations.size();
    }

    @Test
    void testValidCurrencies() {
        assertEquals(0, violations("EUR"));
        assertEquals(0, violations("USD"));
        assertEquals(0, violations("CHF"));
    }

    @Test
    void testInvalidCurrencies() {
        assertEquals(1, violations("eur"), "Expected one violation for lower case");
        assertEquals(1, violations("EURO"), "Expected one violation for an invalid length");
        assertEquals(1, violations("XYZ"), "Expected one violation for an unknown code");
    }

    @Test
    void testNullAndEmptyValues() {
        assertEquals(0, violations(null));
        assertEquals(0, violations(""));
    }
}
