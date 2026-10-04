package com.cycrilabs.vuestra.validation.constraints;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import lombok.Getter;
import lombok.Setter;

import org.junit.jupiter.api.Test;

class IsinValidatorTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Getter
    @Setter
    public static class TestModel {
        @Isin
        private String isin;

        public TestModel(final String isin) {
            this.isin = isin;
        }
    }

    private int violations(final String isin) {
        final Set<ConstraintViolation<TestModel>> violations =
                validator.validate(new TestModel(isin));
        return violations.size();
    }

    @Test
    void testValidIsins() {
        assertEquals(0, violations("US0378331005"));
        assertEquals(0, violations("US5949181045"));
        assertEquals(0, violations("DE000BASF111"));
        assertEquals(0, violations("IE00B4L5Y983"));
    }

    @Test
    void testInvalidIsins() {
        assertEquals(1, violations("US0378331006"),
                "Expected one violation for a wrong check digit");
        assertEquals(1, violations("us0378331005"), "Expected one violation for lower case");
        assertEquals(1, violations("US037833100"), "Expected one violation for an invalid length");
        assertEquals(1, violations("1S0378331005"),
                "Expected one violation for an invalid country");
    }

    @Test
    void testNullAndEmptyValues() {
        assertEquals(0, violations(null));
        assertEquals(0, violations(""));
    }
}
