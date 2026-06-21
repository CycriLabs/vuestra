package com.cycrilabs.vuestra.comments.core.comments.control;

import java.util.stream.Stream;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.cycrilabs.vuestra.comments.api.comments.entity.Status;

@Converter(autoApply = true)
public class StatusConverter implements AttributeConverter<Status, String> {
    @Override
    public String convertToDatabaseColumn(final Status value) {
        if (value == null) {
            return Status.PUBLISHED.name();
        }
        return value.name();
    }

    @Override
    public Status convertToEntityAttribute(final String value) {
        if (value == null) {
            return null;
        }

        return Stream.of(Status.values())
                .filter(c -> c.name().equals(value))
                .findFirst()
                .orElseThrow(IllegalArgumentException::new);
    }
}
