package com.cycrilabs.vuestra.projects.core.workflows.entity;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;

@Converter(autoApply = true)
public class WorkflowStateCategoryConverter
        implements AttributeConverter<WorkflowStateCategory, String> {
    @Override
    public String convertToDatabaseColumn(final WorkflowStateCategory category) {
        if (category == null) {
            return null;
        }
        return category.name();
    }

    @Override
    public WorkflowStateCategory convertToEntityAttribute(final String s) {
        if (s == null) {
            return null;
        }
        return Stream.of(WorkflowStateCategory.values())
                .filter(c -> c.name().equals(s))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
