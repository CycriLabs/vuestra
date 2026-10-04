package com.cycrilabs.vuestra.accounting.core.budgets.control;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Average and median of monthly amounts, used to suggest budgets. A single exceptional month
 * moves the median less than the average.
 */
public final class BudgetStatistics {
    private static final int SCALE = 2;

    private BudgetStatistics() {
    }

    public record Stats(BigDecimal average, BigDecimal median) {
        public static final Stats EMPTY = new Stats(null, null);
    }

    /**
     * @param recentFirst the monthly amounts, most recent month first
     * @param window the number of most recent months to consider
     * @return the statistics or {@link Stats#EMPTY} without months
     */
    public static Stats of(final List<BigDecimal> recentFirst, final int window) {
        final List<BigDecimal> months =
                recentFirst.subList(0, Math.min(window, recentFirst.size()));
        if (months.isEmpty()) {
            return Stats.EMPTY;
        }
        final BigDecimal sum = months.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        final BigDecimal average =
                sum.divide(BigDecimal.valueOf(months.size()), SCALE, RoundingMode.HALF_EVEN);

        final List<BigDecimal> sorted = months.stream().sorted().toList();
        final int middle = sorted.size() / 2;
        final BigDecimal median = sorted.size() % 2 == 1
                                  ? sorted.get(middle)
                                  : sorted.get(middle - 1).add(sorted.get(middle))
                                          .divide(BigDecimal.TWO, SCALE, RoundingMode.HALF_EVEN);
        return new Stats(average, median.setScale(SCALE, RoundingMode.HALF_EVEN));
    }
}
