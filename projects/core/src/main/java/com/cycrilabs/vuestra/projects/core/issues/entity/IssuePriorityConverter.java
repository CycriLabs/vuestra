package com.cycrilabs.vuestra.projects.core.issues.entity;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;

@Converter(autoApply = true)
public class IssuePriorityConverter implements AttributeConverter<IssuePriority, String> {
    @Override
    public String convertToDatabaseColumn(final IssuePriority issuePriority) {
        if (issuePriority == null) {
            return null;
        }
        return issuePriority.name();
    }

    @Override
    public IssuePriority convertToEntityAttribute(final String s) {
        if (s == null) {
            return null;
        }
        return Stream.of(IssuePriority.values())
                .filter(c -> c.name().equals(s))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
