package com.cycrilabs.vuestra.accounting.core.budgets.control;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;

/**
 * Month of a budget. Budgets can be planned from two years ago (or the first entry, if older) up
 * to one year ahead, so that budgets are not generated for arbitrary periods.
 */
public record BudgetMonth(YearMonth month) {
    public static final int YEARS_BACK = 2;
    public static final int YEARS_AHEAD = 1;

    /**
     * @param month the month in the format {@code yyyy-MM}
     * @throws InvalidBudgetException if the month is malformed
     */
    public static BudgetMonth parse(final String month) {
        try {
            return new BudgetMonth(YearMonth.parse(month));
        } catch (final DateTimeParseException | NullPointerException e) {
            throw new InvalidBudgetException(
                    "Invalid budget month \"" + month + "\"; expected the format yyyy-MM");
        }
    }

    /**
     * @param earliestEntry the date of the earliest entry, if any
     * @param today the current date
     * @throws InvalidBudgetException if the month is outside the supported range
     */
    public BudgetMonth validate(final LocalDate earliestEntry, final LocalDate today) {
        final YearMonth current = YearMonth.from(today);
        YearMonth earliest = current.minusYears(YEARS_BACK);
        if (earliestEntry != null && YearMonth.from(earliestEntry).isBefore(earliest)) {
            earliest = YearMonth.from(earliestEntry);
        }
        final YearMonth latest = current.plusYears(YEARS_AHEAD);
        if (month.isBefore(earliest) || month.isAfter(latest)) {
            throw new InvalidBudgetException("Budgets are supported from " + earliest + " to "
                    + latest);
        }
        return this;
    }

    public LocalDate startDate() {
        return month.atDay(1);
    }

    public LocalDate endDate() {
        return month.atEndOfMonth();
    }

    @Override
    public String toString() {
        return month.toString();
    }
}
