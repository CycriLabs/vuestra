package com.cycrilabs.vuestra.accounting.core.budgets.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.core.budgets.control.BudgetStatistics.Stats;

class BudgetStatisticsTest {
    private static final List<BigDecimal> MONTHS = List.of(new BigDecimal("480"),
            new BigDecimal("450"), new BigDecimal("1500"), new BigDecimal("460"));

    @Test
    void medianIsRobustAgainstExceptionalMonths() {
        final Stats stats = BudgetStatistics.of(MONTHS, 3);

        assertThat(stats.average()).isEqualByComparingTo("810");
        assertThat(stats.median()).isEqualByComparingTo("480");
    }

    @Test
    void usesTheAvailableMonthsOnly() {
        final Stats stats = BudgetStatistics.of(MONTHS, 12);

        assertThat(stats.average()).isEqualByComparingTo("722.50");
        assertThat(stats.median()).isEqualByComparingTo("470");
        assertThat(BudgetStatistics.of(List.of(), 3)).isEqualTo(Stats.EMPTY);
    }
}
