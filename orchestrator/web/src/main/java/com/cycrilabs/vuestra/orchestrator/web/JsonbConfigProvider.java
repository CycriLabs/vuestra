package com.cycrilabs.vuestra.orchestrator.web;

import jakarta.inject.Singleton;
import jakarta.json.bind.JsonbConfig;

import com.cycrilabs.vuestra.jax.rs.ext.jsonb.deserializers.LocalDateTimeDeserializer;
import com.cycrilabs.vuestra.jax.rs.ext.jsonb.serializers.LocalDateTimeSerializer;

import io.quarkus.jsonb.JsonbConfigCustomizer;

@Singleton
public class JsonbConfigProvider implements JsonbConfigCustomizer {
    @Override
    public void customize(final JsonbConfig jsonbConfig) {
        jsonbConfig.withSerializers(new LocalDateTimeSerializer());
        jsonbConfig.withDeserializers(new LocalDateTimeDeserializer());
    }
}
