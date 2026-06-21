package com.cycrilabs.vuestra.bpm.api.processes.control;

import java.io.InputStream;
import java.util.Map;

public interface JsonMapper {
    <T> T fromJson(final String json, final Class<T> typeClass);

    Map<String, Object> fromJsonAsMap(final String json);

    Map<String, String> fromJsonAsStringMap(final String json);

    String toJson(final Object value);

    String validateJson(final String propertyName, final String jsonInput);

    String validateJson(final String propertyName, final InputStream jsonInput);
}
