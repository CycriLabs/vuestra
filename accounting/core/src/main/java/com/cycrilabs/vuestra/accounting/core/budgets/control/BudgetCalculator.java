package com.cycrilabs.vuestra.accounting.core.budgets.control;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Calculates the figures of a budget from its plan and the actual amounts. Allocations are made
 * to root categories; spending in subcategories counts for their root category, so that
 * allocations are never counted twice.
 */
public final class BudgetCalculator {
    private BudgetCalculator() {
    }

    /**
     * Planned amounts; {@code null} if not planned.
     */
    public record Plan(BigDecimal budgetedSpending, BigDecimal expectedIncome,
                       Map<UUID, BigDecimal> allocations) {
    }

    /**
     * Actual amounts of the month (positive totals).
     *
     * @param spendingByCategory spending per (sub)category; {@code null} for uncategorized
     */
    public record Actuals(BigDecimal income, BigDecimal spending,
                          Map<UUID, BigDecimal> spendingByCategory) {
    }

    public record CategoryResult(UUID categoryId, BigDecimal budgetedSpending,
                                 BigDecimal actualSpending, BigDecimal availableToSpend,
                                 Map<UUID, BigDecimal> subcategorySpending) {
    }

    public record Result(BigDecimal budgetedSpending, BigDecimal actualSpending,
                         BigDecimal availableToSpend, BigDecimal allocatedSpending,
                         BigDecimal availableToAllocate, BigDecimal expectedIncome,
                         BigDecimal actualIncome, BigDecimal remainingExpectedIncome,
                         List<CategoryResult> categories) {
    }

    /**
     * @param plan the planned amounts
     * @param rootCategories the root expense categories of the budget, in display order
     * @param parents the parent of every subcategory
     * @param actuals the actual amounts of the month
     */
    public static Result calculate(final Plan plan, final List<UUID> rootCategories,
            final Map<UUID, UUID> parents, final Actuals actuals) {
        final Map<UUID, BigDecimal> rootSpending = new LinkedHashMap<>();
        final Map<UUID, Map<UUID, BigDecimal>> subcategorySpending = new LinkedHashMap<>();
        actuals.spendingByCategory().forEach((categoryId, amount) -> {
            if (categoryId == null) {
                return;
            }
            final UUID rootId = parents.getOrDefault(categoryId, categoryId);
            rootSpending.merge(rootId, amount, BigDecimal::add);
            if (!rootId.equals(categoryId)) {
                subcategorySpending.computeIfAbsent(rootId, id -> new LinkedHashMap<>())
                        .merge(categoryId, amount, BigDecimal::add);
            }
        });

        BigDecimal allocated = BigDecimal.ZERO;
        final List<CategoryResult> categories = new ArrayList<>();
        for (final UUID rootId : rootCategories) {
            final BigDecimal budgeted =
                    plan.allocations().getOrDefault(rootId, BigDecimal.ZERO);
            final BigDecimal actual = rootSpending.getOrDefault(rootId, BigDecimal.ZERO);
            allocated = allocated.add(budgeted);
            categories.add(new CategoryResult(rootId, budgeted, actual, budgeted.subtract(actual),
                    subcategorySpending.getOrDefault(rootId, Map.of())));
        }

        return new Result(
                plan.budgetedSpending(),
                actuals.spending(),
                minus(plan.budgetedSpending(), actuals.spending()),
                allocated,
                minus(plan.budgetedSpending(), allocated),
                plan.expectedIncome(),
                actuals.income(),
                minus(plan.expectedIncome(), actuals.income()),
                categories);
    }

    private static BigDecimal minus(final BigDecimal planned, final BigDecimal amount) {
        return planned == null ? null : planned.subtract(amount);
    }
}
