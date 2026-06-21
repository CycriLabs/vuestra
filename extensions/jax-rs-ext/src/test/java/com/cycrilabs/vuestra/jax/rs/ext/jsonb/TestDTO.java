package com.cycrilabs.vuestra.jax.rs.ext.jsonb;

import java.time.LocalDateTime;

import jakarta.json.bind.annotation.JsonbTypeDeserializer;
import jakarta.json.bind.annotation.JsonbTypeSerializer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.jsonb.deserializers.LocalDateTimeDeserializer;
import com.cycrilabs.vuestra.jax.rs.ext.jsonb.serializers.LocalDateTimeSerializer;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TestDTO {
    @JsonbTypeDeserializer(LocalDateTimeDeserializer.class)
    @JsonbTypeSerializer(LocalDateTimeSerializer.class)
    private LocalDateTime issueDate;
}
