package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import jakarta.validation.constraints.NotNull;

/**
 * The recurrence of a desk booking series: the dates from the start until the end date (both
 * inclusive), daily every {@code interval} days or weekly on the weekdays of every
 * {@code interval}-th week. Weeks start on Monday and are counted from the week of the start
 * date.
 *
 * @param weekdays
 *         the weekdays of weekly series; ignored for daily ones
 */
public record DeskBookingRecurrence(@NotNull LocalDate startDate, @NotNull LocalDate endDate,
                                    @NotNull DeskBookingFrequency frequency, int interval,
                                    Set<DayOfWeek> weekdays) {
    /**
     * The dates of the recurrence in ascending order; empty if the end lies before the start,
     * the interval is not positive or a weekly recurrence has no weekdays.
     */
    public List<LocalDate> dates() {
        if (endDate.isBefore(startDate) || interval < 1) {
            return List.of();
        }
        final List<LocalDate> dates = new ArrayList<>();
        if (frequency == DeskBookingFrequency.DAILY) {
            for (LocalDate date = startDate; !date.isAfter(endDate);
                    date = date.plusDays(interval)) {
                dates.add(date);
            }
            return Collections.unmodifiableList(dates);
        }
        if (weekdays == null || weekdays.isEmpty()) {
            return List.of();
        }
        final LocalDate firstMonday = startDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        for (LocalDate monday = firstMonday; !monday.isAfter(endDate);
                monday = monday.plusWeeks(interval)) {
            for (final DayOfWeek weekday : DayOfWeek.values()) {
                final LocalDate date = monday.plusDays(weekday.ordinal());
                if (weekdays.contains(weekday) && !date.isBefore(startDate)
                        && !date.isAfter(endDate)) {
                    dates.add(date);
                }
            }
        }
        return Collections.unmodifiableList(dates);
    }

    /**
     * Whether the date is one of the dates of the recurrence.
     */
    public boolean contains(@NotNull final LocalDate date) {
        if (date.isBefore(startDate) || date.isAfter(endDate) || interval < 1) {
            return false;
        }
        if (frequency == DeskBookingFrequency.DAILY) {
            return ChronoUnit.DAYS.between(startDate, date) % interval == 0;
        }
        final LocalDate firstMonday = startDate.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        final LocalDate monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return weekdays != null && weekdays.contains(date.getDayOfWeek())
                && ChronoUnit.WEEKS.between(firstMonday, monday) % interval == 0;
    }
}
