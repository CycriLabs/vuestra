package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Stores a set of weekdays as their names separated by commas, in the order of the week.
 */
@Converter
public class DayOfWeekSetConverter implements AttributeConverter<Set<DayOfWeek>, String> {
    private static final String SEPARATOR = ",";

    @Override
    public String convertToDatabaseColumn(final Set<DayOfWeek> days) {
        if (days == null) {
            return null;
        }
        return days.stream()
                .sorted()
                .map(DayOfWeek::name)
                .collect(Collectors.joining(SEPARATOR));
    }

    @Override
    public Set<DayOfWeek> convertToEntityAttribute(final String value) {
        if (value == null) {
            return null;
        }
        final EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        Arrays.stream(value.split(SEPARATOR))
                .map(String::strip)
                .filter(name -> !name.isEmpty())
                .map(DayOfWeek::valueOf)
                .forEach(days::add);
        return days;
    }
}
