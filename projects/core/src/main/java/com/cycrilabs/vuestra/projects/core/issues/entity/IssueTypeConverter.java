package com.cycrilabs.vuestra.projects.core.issues.entity;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;

@Converter(autoApply = true)
public class IssueTypeConverter implements AttributeConverter<IssueType, String> {
    @Override
    public String convertToDatabaseColumn(final IssueType issueType) {
        if (issueType == null) {
            return null;
        }
        return issueType.name();
    }

    @Override
    public IssueType convertToEntityAttribute(final String s) {
        if (s == null) {
            return null;
        }
        return Stream.of(IssueType.values())
                .filter(c -> c.name().equals(s))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
