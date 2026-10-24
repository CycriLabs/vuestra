package com.cycrilabs.vuestra.projects.core.sprints.entity;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;

@Converter(autoApply = true)
public class SprintStateConverter implements AttributeConverter<SprintState, String> {
    @Override
    public String convertToDatabaseColumn(final SprintState state) {
        if (state == null) {
            return null;
        }
        return state.name();
    }

    @Override
    public SprintState convertToEntityAttribute(final String s) {
        if (s == null) {
            return null;
        }
        return Stream.of(SprintState.values())
                .filter(c -> c.name().equals(s))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
