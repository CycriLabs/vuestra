package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class DayOfWeekSetConverterTest {
    private final DayOfWeekSetConverter converter = new DayOfWeekSetConverter();

    @Test
    void storesTheDaysInTheOrderOfTheWeek() {
        assertThat(converter.convertToDatabaseColumn(Set.of(FRIDAY, MONDAY, WEDNESDAY)))
                .isEqualTo("MONDAY,WEDNESDAY,FRIDAY");
        assertThat(converter.convertToDatabaseColumn(Set.of())).isEmpty();
    }

    @Test
    void readsTheStoredDays() {
        assertThat(converter.convertToEntityAttribute("MONDAY,WEDNESDAY,FRIDAY"))
                .containsExactly(MONDAY, WEDNESDAY, FRIDAY);
        assertThat(converter.convertToEntityAttribute("")).isEmpty();
    }

    @Test
    void roundTripsAllDays() {
        final Set<DayOfWeek> all = EnumSet.allOf(DayOfWeek.class);

        assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(all)))
                .isEqualTo(all);
    }
}
