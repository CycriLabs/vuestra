package com.cycrilabs.vuestra.utility.json;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Map;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.ws.rs.core.GenericType;

import lombok.NoArgsConstructor;

/**
 * Helper class to convert JSON to/from objects. It uses the JSON-B API.
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class JsonUtil {
    private static final Type KEY_VALUE_TYPE = new GenericType<Map<String, Object>>() {
    }.getType();

    /**
     * Converts the given object to a JSON string.
     *
     * @param object
     *         object to convert
     * @return JSON string
     */
    public static String toJson(final Object object) {
        try (final Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.toJson(object);
        } catch (final Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Converts the given JSON string to an object of the given class.
     *
     * @param content
     *         JSON string
     * @param dtoClass
     *         class of the object to convert to
     * @param <T>
     *         type of the object to convert to
     * @return object of the given class
     */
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

    /**
     * Converts the given JSON string to an object of the given class.
     *
     * @param content
     *         JSON string
     * @param dtoType
     *         type of the object to convert to
     * @param <T>
     *         type of the object to convert to
     * @return object of the given class
     */
    public static <T> T fromJson(final String content, final Type dtoType) {
        if (content == null || content.isEmpty()) {
            return null;
        }

        try (final Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.fromJson(content, dtoType);
        } catch (final Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Converts the given JSON string to an object of the given class.
     *
     * @param content
     *         JSON string as input stream
     * @param dtoType
     *         type of the object to convert to
     * @param <T>
     *         type of the object to convert to
     * @return object of the given class
     */
    public static <T> T readJson(final InputStream content, final Type dtoType) {
        if (content == null) {
            return null;
        }

        try (final Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.fromJson(content, dtoType);
        } catch (final Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Converts the given object to a map.
     *
     * @param object
     *         object to convert
     * @return map representation of the object
     */
    public static Map<String, Object> toMap(final Object object) {
        return fromJson(toJson(object), KEY_VALUE_TYPE);
    }
}
