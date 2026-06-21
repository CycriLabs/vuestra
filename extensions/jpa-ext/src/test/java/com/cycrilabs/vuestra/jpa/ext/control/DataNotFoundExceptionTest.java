package com.cycrilabs.vuestra.jpa.ext.control;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DataNotFoundExceptionTest {
    @Test
    void testConstructor_WithMessage() {
        final DataNotFoundException exception = new DataNotFoundException("message");
        assertEquals("message", exception.getMessage());
    }

    @Test
    void testConstructor_WithBusinessTypeAndBusinessIdentifier() {
        final DataNotFoundException exception =
                new DataNotFoundException("businessType", "businessIdentifier");
        assertEquals("Entity of type \"businessType\" with key \"businessIdentifier\" not found",
                exception.getMessage());
    }
}
