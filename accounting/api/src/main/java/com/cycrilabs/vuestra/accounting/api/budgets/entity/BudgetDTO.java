package com.cycrilabs.vuestra.accounting.api.budgets.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Monthly budget with its actual income and spending. Actual amounts are always calculated from
 * the ledger; only the planned amounts are stored. All amounts are positive and in the
 * {@link #currency} of the budget.
 */
@Getter
@Setter
@NoArgsConstructor
public class BudgetDTO {
    /**
     * ID of the stored budget; {@code null} if nothing was planned for the month yet.
     */
    private UUID id;
    /**
     * Month of the budget, e.g. {@code 2026-10}.
     */
    private String month;
    private String previousMonth;
    private String nextMonth;
    /**
     * Whether the budget is the one of the current month.
     */
    private boolean current;
    private LocalDate startDate;
    private LocalDate endDate;
    private String currency;
    /**
     * How much the household intends to spend in the month; {@code null} if not planned.
     */
    private BigDecimal budgetedSpending;
    /**
     * Spending of the month that counts for budgets (see the financial classification).
     */
    private BigDecimal actualSpending;
    /**
     * {@code budgetedSpending - actualSpending}; negative if overspent.
     */
    private BigDecimal availableToSpend;
    /**
     * Sum of the amounts allocated to categories.
     */
    private BigDecimal allocatedSpending;
    /**
     * {@code budgetedSpending - allocatedSpending}: the part of the budget not yet assigned to a
     * category.
     */
    private BigDecimal availableToAllocate;
    /**
     * Income the household expects in the month; {@code null} if not planned.
     */
    private BigDecimal expectedIncome;
    private BigDecimal actualIncome;
    /**
     * {@code expectedIncome - actualIncome}.
     */
    private BigDecimal remainingExpectedIncome;
    /**
     * Allocations per root expense category.
     */
    private List<BudgetCategoryDTO> categories;
}
