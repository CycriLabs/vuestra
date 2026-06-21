package com.cycrilabs.vuestra.jax.rs.ext.jsonb.serializers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.jax.rs.ext.TestUtils;
import com.cycrilabs.vuestra.jax.rs.ext.jsonb.TestDTO;

class LocalDateTimeSerializerTest {
    @Test
    void testDeserialize() {
        final TestDTO dto = new TestDTO();
        dto.setIssueDate(LocalDateTime.of(2024, 11, 11, 9, 56, 56));

        final String json = TestUtils.toJson(dto);

        assertEquals("{\"issueDate\":\"2024-11-11T09:56:56.000\"}", json);
    }
}
