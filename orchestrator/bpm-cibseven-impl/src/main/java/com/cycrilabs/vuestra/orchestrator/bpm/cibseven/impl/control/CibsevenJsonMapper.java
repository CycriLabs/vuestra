package com.cycrilabs.vuestra.orchestrator.bpm.cibseven.impl.control;

import java.io.InputStream;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.GenericType;

import com.cycrilabs.vuestra.bpm.api.processes.control.JsonMapper;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ClientException;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@ApplicationScoped
public class CibsevenJsonMapper implements JsonMapper {
    private static final GenericType<Map<String, Object>> MAP_TYPE_REFERENCE =
            new GenericType<>() {
            };

    private static final GenericType<Map<String, String>> STRING_MAP_TYPE_REFERENCE =
            new GenericType<>() {
            };

    @Override
    public <T> T fromJson(final String json, final Class<T> typeClass) {
        return JsonUtil.fromJson(json, typeClass);
    }

    @Override
    public Map<String, Object> fromJsonAsMap(final String json) {
        return JsonUtil.fromJson(json, MAP_TYPE_REFERENCE.getType());
    }

    @Override
    public Map<String, String> fromJsonAsStringMap(final String json) {
        return JsonUtil.fromJson(json, STRING_MAP_TYPE_REFERENCE.getType());
    }

    @Override
    public String toJson(final Object value) {
        return JsonUtil.toJson(value);
    }

    @Override
    public String validateJson(final String propertyName, final String jsonInput) {
        try {
            return JsonUtil.fromJson(jsonInput, MAP_TYPE_REFERENCE.getType());
        } catch (final IllegalStateException e) {
            throw new ClientException(
                    String.format("Failed to validate json input '%s' for property '%s'", jsonInput,
                            propertyName), e);
        }
    }

    @Override
    public String validateJson(final String propertyName, final InputStream jsonInput) {
        try {
            return JsonUtil.readJson(jsonInput, MAP_TYPE_REFERENCE.getType());
        } catch (final IllegalStateException e) {
            throw new ClientException(
                    String.format("Failed to validate json input '%s' for property '%s'", jsonInput,
                            propertyName), e);
        }
    }
}
