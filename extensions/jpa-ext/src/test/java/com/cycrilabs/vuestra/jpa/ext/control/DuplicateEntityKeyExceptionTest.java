package com.cycrilabs.vuestra.jpa.ext.control;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DuplicateEntityKeyExceptionTest {
    @Test
    void testConstructor_WithMessage() {
        final DuplicateEntityKeyException exception = new DuplicateEntityKeyException("message");
        assertEquals("message", exception.getMessage());
    }

    @Test
    void testConstructor_WithBusinessTypeAndBusinessIdentifier() {
        final DuplicateEntityKeyException exception =
                new DuplicateEntityKeyException("businessType", "businessIdentifier");
        assertEquals(
                "Entity of type \"businessType\" with key \"businessIdentifier\" already exists",
                exception.getMessage());
    }
}
