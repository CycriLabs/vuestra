package com.cycrilabs.vuestra.orchestrator.bpm.cibseven.impl.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Map;

import org.cibseven.bpm.engine.variable.value.BytesValue;
import org.junit.jupiter.api.Test;

class CibsevenProcessVariableConverterTest {
    private final CibsevenProcessVariableConverter converter =
            new CibsevenProcessVariableConverter();

    @Test
    void serializesSmallObjectsAsString() {
        final Object serialized = converter.serialize(Map.of("name", "short"));
        assertInstanceOf(String.class, serialized);
        assertEquals("short", converter.deserialize(serialized, Map.class).get("name"));
    }

    @Test
    void serializesLargeObjectsAsBytes() {
        final String content = "x".repeat(CibsevenProcessVariableConverter.MAX_STRING_LENGTH);
        final Object serialized = converter.serialize(Map.of("content", content));
        final BytesValue bytes = assertInstanceOf(BytesValue.class, serialized);

        // the engine returns the plain byte array when the variable is read
        assertEquals(content,
                converter.deserialize(bytes.getValue(), Map.class).get("content"));
        final Object json = CibsevenProcessVariableConverter
                .toJsonVariables(Map.of("result", bytes.getValue()))
                .get("result");
        assertInstanceOf(String.class, json);
        assertEquals(content, converter.deserialize(json, Map.class).get("content"));
    }
}
