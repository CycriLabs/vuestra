package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import com.cycrilabs.vuestra.accounting.api.reports.entity.ReportInterval;

/**
 * Creates the dates of time series.
 */
public final class ReportDates {
    private ReportDates() {
    }

    /**
     * Returns the start date and every following date in the given interval up to the end date;
     * the end date is always the last date.
     */
    public static List<LocalDate> series(final LocalDate start, final LocalDate end,
            final ReportInterval interval) {
        final List<LocalDate> dates = new ArrayList<>();
        for (int i = 0; ; i++) {
            final LocalDate date = switch (interval) {
                case DAY -> start.plusDays(i);
                case WEEK -> start.plusWeeks(i);
                case MONTH -> start.plusMonths(i);
            };
            if (!date.isBefore(end)) {
                break;
            }
            dates.add(date);
        }
        dates.add(end);
        return dates;
    }

    /**
     * Returns every day of the period, or the given number of evenly spaced days if the period is
     * longer; the first and the last day are included.
     */
    public static List<LocalDate> sample(final LocalDate start, final LocalDate end,
            final int maxDates) {
        final long days = ChronoUnit.DAYS.between(start, end);
        if (days < 0 || maxDates < 1) {
            return List.of();
        }
        if (days < maxDates) {
            return start.datesUntil(end.plusDays(1)).toList();
        }
        if (maxDates == 1) {
            return List.of(end);
        }
        return IntStream.range(0, maxDates)
                .mapToObj(i -> start.plusDays(days * i / (maxDates - 1)))
                .toList();
    }
}
