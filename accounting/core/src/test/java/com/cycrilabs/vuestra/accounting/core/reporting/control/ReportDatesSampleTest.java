package com.cycrilabs.vuestra.accounting.core.reporting.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ReportDatesSampleTest {
    private static final LocalDate START = LocalDate.of(2026, 3, 27);

    @Test
    void returnsEveryDayOfAShortPeriod() {
        assertThat(ReportDates.sample(START, START.plusDays(3), 100))
                .containsExactly(START, START.plusDays(1), START.plusDays(2), START.plusDays(3));
    }

    @Test
    void returnsASingleDay() {
        assertThat(ReportDates.sample(START, START, 100)).containsExactly(START);
    }

    @Test
    void spreadsTheDatesOverALongPeriod() {
        assertThat(ReportDates.sample(START, START.plusDays(364), 100)).hasSize(100)
                .doesNotHaveDuplicates()
                .isSorted()
                .startsWith(START)
                .endsWith(START.plusDays(364));
    }

    @Test
    void returnsNothingForAnEmptyPeriod() {
        assertThat(ReportDates.sample(START, START.minusDays(1), 100)).isEmpty();
        assertThat(ReportDates.sample(START, START.plusDays(1), 0)).isEmpty();
    }
}
