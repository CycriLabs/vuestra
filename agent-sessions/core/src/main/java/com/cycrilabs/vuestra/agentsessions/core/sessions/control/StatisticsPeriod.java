package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StatisticsInterval;

/**
 * A period divided into the local days or weeks of a time zone.
 *
 * @param from
 *         the start, inclusive
 * @param to
 *         the end, exclusive; after the start
 */
record StatisticsPeriod(Instant from, Instant to, StatisticsInterval interval, ZoneId timeZone) {
    /**
     * Number of local days the period touches, also those it covers only in part.
     */
    long days() {
        return ChronoUnit.DAYS.between(localDay(from), lastDay()) + 1;
    }

    /**
     * The first days of all intervals the period touches, in order.
     */
    List<LocalDate> starts() {
        final int step = interval == StatisticsInterval.WEEK ? 7 : 1;
        return startOf(from).datesUntil(lastDay().plusDays(1), Period.ofDays(step))
                .toList();
    }

    /**
     * The first day of the interval the time belongs to.
     */
    LocalDate startOf(final Instant time) {
        final LocalDate day = localDay(time);
        return interval == StatisticsInterval.WEEK
               ? day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
               : day;
    }

    private LocalDate lastDay() {
        return localDay(to.minusNanos(1));
    }

    private LocalDate localDay(final Instant time) {
        return LocalDate.ofInstant(time, timeZone);
    }
}
