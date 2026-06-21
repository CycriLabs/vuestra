package com.cycrilabs.vuestra.projects.core.projects.entity;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectType;

@Converter(autoApply = true)
public class ProjectTypeConverter implements AttributeConverter<ProjectType, String> {
    @Override
    public String convertToDatabaseColumn(final ProjectType projectType) {
        if (projectType == null) {
            return null;
        }
        return projectType.name();
    }

    @Override
    public ProjectType convertToEntityAttribute(final String s) {
        if (s == null) {
            return null;
        }

        return Stream.of(ProjectType.values())
                .filter(c -> c.name().equals(s))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
