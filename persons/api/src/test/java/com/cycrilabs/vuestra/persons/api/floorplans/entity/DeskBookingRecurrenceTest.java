package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.WEDNESDAY;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;

class DeskBookingRecurrenceTest {
    // a Wednesday
    private static final LocalDate START = LocalDate.of(2026, 11, 11);

    @Test
    void dailyRepeatsEveryNDaysUntilTheEndDateInclusive() {
        assertThat(new DeskBookingRecurrence(START, START.plusDays(6), DeskBookingFrequency.DAILY,
                3, null).dates())
                .containsExactly(START, START.plusDays(3), START.plusDays(6));
    }

    @Test
    void weeklyStartsInTheWeekOfTheStartDateWithoutEarlierWeekdays() {
        assertThat(new DeskBookingRecurrence(START, START.plusDays(9),
                DeskBookingFrequency.WEEKLY, 1, Set.of(MONDAY, WEDNESDAY, FRIDAY)).dates())
                .containsExactly(LocalDate.of(2026, 11, 11), LocalDate.of(2026, 11, 13),
                        LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 18),
                        LocalDate.of(2026, 11, 20));
    }

    @Test
    void weeklyEveryOtherWeekCountsWeeksFromTheStartWeek() {
        assertThat(new DeskBookingRecurrence(START, LocalDate.of(2026, 12, 9),
                DeskBookingFrequency.WEEKLY, 2, Set.of(MONDAY, WEDNESDAY)).dates())
                .containsExactly(LocalDate.of(2026, 11, 11), LocalDate.of(2026, 11, 23),
                        LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 7),
                        LocalDate.of(2026, 12, 9));
    }

    @Test
    void invalidRecurrencesHaveNoDates() {
        assertThat(new DeskBookingRecurrence(START, START.minusDays(1),
                DeskBookingFrequency.DAILY, 1, null).dates()).isEmpty();
        assertThat(new DeskBookingRecurrence(START, START.plusDays(7),
                DeskBookingFrequency.WEEKLY, 1, Set.of()).dates()).isEmpty();
        assertThat(new DeskBookingRecurrence(START, START.plusDays(7),
                DeskBookingFrequency.DAILY, 0, null).dates()).isEmpty();
    }

    @Test
    void containsMatchesTheDates() {
        final DeskBookingRecurrence recurrence = new DeskBookingRecurrence(START,
                LocalDate.of(2026, 12, 31), DeskBookingFrequency.WEEKLY, 2,
                Set.of(MONDAY, WEDNESDAY));
        assertThat(recurrence.dates()).allMatch(recurrence::contains);
        assertThat(START.datesUntil(LocalDate.of(2027, 1, 1))
                .filter(recurrence::contains)
                .toList()).isEqualTo(recurrence.dates());
        final DeskBookingRecurrence daily = new DeskBookingRecurrence(START, START.plusDays(10),
                DeskBookingFrequency.DAILY, 3, null);
        assertThat(START.datesUntil(START.plusDays(20)).filter(daily::contains).toList())
                .isEqualTo(daily.dates());
    }
}
