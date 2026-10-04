package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
}
