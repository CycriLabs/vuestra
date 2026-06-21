package com.cycrilabs.vuestra.jax.rs.ext;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

public class TestUtils {
    public static String toJson(final Object object) {
        try (final Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.toJson(object);
        } catch (final Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T> T fromJson(final String content, final Class<T> dtoClass) {
        if (content == null || content.isEmpty()) {
            return null;
        }

        try (final Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.fromJson(content, dtoClass);
        } catch (final Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
