package com.cycrilabs.vuestra.orchestrator.bpm.cibseven.impl.control;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;

import org.cibseven.bpm.engine.variable.Variables;

import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@ApplicationScoped
public class CibsevenProcessVariableConverter implements ProcessVariableConverter {
    /**
     * Maximum length of string variables. The engine stores strings in VARCHAR(4000) columns
     * (e.g. in the history), so longer JSON documents are stored as byte arrays instead.
     */
    public static final int MAX_STRING_LENGTH = 4000;

    @Override
    public Object serialize(final Object data) {
        if (data.getClass().isPrimitive()) {
            return data;
        }
        final String json = JsonUtil.toJson(data);
        if (json != null && json.length() > MAX_STRING_LENGTH) {
            return Variables.byteArrayValue(json.getBytes(StandardCharsets.UTF_8));
        }
        return json;
    }

    @Override
    public <T> T deserialize(final Object data, final Class<T> type) {
        if (data instanceof final byte[] bytes && type != byte[].class) {
            return deserialize(new String(bytes, StandardCharsets.UTF_8), type);
        }

        if (type.isPrimitive() && type.isInstance(data)) {
            return type.cast(data);
        }

        if (type.isInstance(data)) {
            return type.cast(data);
        }

        if (type == String.class && data instanceof String) {
            return type.cast(data);
        }

        return JsonUtil.fromJson(data.toString(), type);
    }

    /**
     * Converts variables that were stored as byte arrays by {@link #serialize(Object)} back to
     * their JSON string representation.
     *
     * @param variables the process variables
     * @return a copy of the variables with byte arrays converted to strings
     */
    public static Map<String, Object> toJsonVariables(final Map<String, Object> variables) {
        final Map<String, Object> result = new LinkedHashMap<>();
        variables.forEach((name, value) -> result.put(name,
                value instanceof final byte[] bytes
                ? new String(bytes, StandardCharsets.UTF_8)
                : value));
        return result;
    }
}
