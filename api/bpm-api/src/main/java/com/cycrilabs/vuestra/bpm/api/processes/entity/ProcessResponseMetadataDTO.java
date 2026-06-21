package com.cycrilabs.vuestra.bpm.api.processes.entity;

import java.time.LocalDateTime;

import jakarta.json.bind.annotation.JsonbTypeDeserializer;
import jakarta.json.bind.annotation.JsonbTypeSerializer;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.jsonb.deserializers.LocalDateTimeDeserializer;
import com.cycrilabs.vuestra.jax.rs.ext.jsonb.serializers.LocalDateTimeSerializer;

@Getter
@Setter
public class ProcessResponseMetadataDTO {
    /**
     * The ID of the executed process.
     */
    protected String processId;
    /**
     * The name of the executed process.
     */
    protected String processInstanceId;
    /**
     * The process' (initial) start time.
     */
    @JsonbTypeSerializer(LocalDateTimeSerializer.class)
    @JsonbTypeDeserializer(LocalDateTimeDeserializer.class)
    protected LocalDateTime processStartTime;
}
