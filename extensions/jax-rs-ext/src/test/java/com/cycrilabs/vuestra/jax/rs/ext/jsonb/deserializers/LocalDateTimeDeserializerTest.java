package com.cycrilabs.vuestra.jax.rs.ext.jsonb.deserializers;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.cycrilabs.vuestra.jax.rs.ext.TestUtils;
import com.cycrilabs.vuestra.jax.rs.ext.jsonb.TestDTO;

class LocalDateTimeDeserializerTest {
    @ParameterizedTest
    @CsvSource({
            "2024-11-11T09:00",
            "2024-11-11T09:56:33",
            "2024-11-11T09:56:33.333",
            "2024-11-11T09:56:33.333Z",
            "2024-11-11T09:56:33.333+02",
            "2024-11-11T09:56:33.333-02",
            "2024-11-11T09:56:33.333+02:00",
            "2024-11-11T09:56:33.333-02:00",
    })
    void testDeserializeLocalDateTime(final String localDateTime) {
        final String str = """
                {
                    "issueDate": "%s"
                }
                """.formatted(localDateTime);

        final TestDTO dto = TestUtils.fromJson(str, TestDTO.class);

        assertNotNull(dto);
    }
}
