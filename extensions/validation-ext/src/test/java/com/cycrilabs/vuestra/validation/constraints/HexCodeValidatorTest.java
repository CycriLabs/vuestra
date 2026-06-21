package com.cycrilabs.vuestra.validation.constraints;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import lombok.Getter;
import lombok.Setter;

import org.junit.jupiter.api.Test;

class HexCodeValidatorTest {
    private final Validator validator;

    public HexCodeValidatorTest() {
        final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Getter
    @Setter
    public static class TestModel {
        @HexCode
        private String color;

        public TestModel(final String color) {
            this.color = color;
        }
    }

    @Test
    void testValidHexCodes() {
        TestModel model = new TestModel("#FFFFFF");
        Set<ConstraintViolation<TestModel>> violations = validator.validate(model);
        assertEquals(0, violations.size(), "Expected no violations for a valid hex code");

        model = new TestModel("#FFF");
        violations = validator.validate(model);
        assertEquals(0, violations.size(), "Expected no violations for a valid short hex code");
    }

    @Test
    void testInvalidHexCodes() {
        TestModel model = new TestModel("123456");
        Set<ConstraintViolation<TestModel>> violations = validator.validate(model);
        assertEquals(1, violations.size(), "Expected one violation for a missing '#'");

        model = new TestModel("#GGGGGG");
        violations = validator.validate(model);
        assertEquals(1, violations.size(), "Expected one violation for invalid characters");

        model = new TestModel("#1234");
        violations = validator.validate(model);
        assertEquals(1, violations.size(), "Expected one violation for an invalid length");
    }

    @Test
    void testNullAndEmptyValues() {
        TestModel model = new TestModel(null);
        Set<ConstraintViolation<TestModel>> violations = validator.validate(model);
        assertEquals(0, violations.size(), "Expected no violations for null value");

        model = new TestModel("");
        violations = validator.validate(model);
        assertEquals(0, violations.size(), "Expected no violations for empty value");
    }
}
