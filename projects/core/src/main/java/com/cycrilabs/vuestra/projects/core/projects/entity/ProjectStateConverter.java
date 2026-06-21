package com.cycrilabs.vuestra.projects.core.projects.entity;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectState;

@Converter(autoApply = true)
public class ProjectStateConverter implements AttributeConverter<ProjectState, String> {
    @Override
    public String convertToDatabaseColumn(final ProjectState projectState) {
        return projectState == null
               ? null
               : projectState.name();
    }

    @Override
    public ProjectState convertToEntityAttribute(final String s) {
        return s == null
               ? null
               : Stream.of(ProjectState.values())
                       .filter(c -> c.name().equals(s))
                       .findFirst()
                       .orElseThrow(IllegalArgumentException::new);
    }
}
