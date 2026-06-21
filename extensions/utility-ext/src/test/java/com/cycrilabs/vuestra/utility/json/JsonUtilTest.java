package com.cycrilabs.vuestra.utility.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import jakarta.ws.rs.core.GenericType;

import org.junit.jupiter.api.Test;

class JsonUtilTest {
    private static final GenericType<DTO> TYPE_REFERENCE = new GenericType<>() {
    };

    @Test
    void test_ToJson_DTOGiven() {
        final String json = JsonUtil.toJson(new DTO("test"));

        assertEquals("{\"value\":\"test\"}", json);
    }

    @Test
    void test_ToJson_NullGiven() {
        final String json = JsonUtil.toJson(null);

        assertEquals("null", json);
    }

    @Test
    void test_FromJson_JSONGiven() {
        final DTO dto = JsonUtil.fromJson("{\"value\":\"test\"}", DTO.class);

        assertEquals("test", dto.getValue());
    }

    @Test
    void test_FromJson_NullGiven() {
        final DTO dto = JsonUtil.fromJson(null, DTO.class);

        assertNull(dto);
    }

    @Test
    void test_FromJson_EmptyJSONGiven() {
        final DTO dto = JsonUtil.fromJson("", DTO.class);

        assertNull(dto);
    }

    @Test
    void test_FromJson_InvalidJSONGiven() {
        assertThrows(IllegalStateException.class, () -> JsonUtil.fromJson("invalid", DTO.class));
    }

    @Test
    void test_FromJson_JSONGiven_WithType() {
        final DTO dto = JsonUtil.fromJson("{\"value\":\"test\"}", TYPE_REFERENCE.getType());

        assertEquals("test", dto.getValue());
    }

    @Test
    void test_FromJson_NullGiven_WithType() {
        final DTO dto = JsonUtil.fromJson(null, TYPE_REFERENCE.getType());

        assertNull(dto);
    }

    @Test
    void test_FromJson_EmptyJSONGiven_WithType() {
        final DTO dto = JsonUtil.fromJson("", TYPE_REFERENCE.getType());

        assertNull(dto);
    }

    @Test
    void test_FromJson_InvalidJSONGiven_WithType() {
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.fromJson("invalid", TYPE_REFERENCE.getType()));
    }

    @Test
    void test_ReadJson_JSONGiven_WithType() {
        final DTO dto = JsonUtil.readJson(new ByteArrayInputStream("{\"value\":\"test\"}".getBytes(
                StandardCharsets.UTF_8)), TYPE_REFERENCE.getType());

        assertEquals("test", dto.getValue());
    }

    @Test
    void test_ReadJson_EmptyJSONGiven_WithType() {
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.readJson(new ByteArrayInputStream("".getBytes(
                        StandardCharsets.UTF_8)), TYPE_REFERENCE.getType()));
    }

    @Test
    void test_ReadJson_InvalidJSONGiven_WithType() {
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.readJson(new ByteArrayInputStream("invalid".getBytes(
                        StandardCharsets.UTF_8)), TYPE_REFERENCE.getType()));
    }

    @Test
    void test_covertObjectToMap() {
        final DTO dto = new DTO("test");
        final var map = JsonUtil.toMap(dto);

        assertEquals(1, map.size());
        assertEquals("test", map.get("value"));
    }
}
