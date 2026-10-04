package com.cycrilabs.vuestra.accounting.api.budgets.entity;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Allocation of a budget to a root expense category. Spending in subcategories counts for their
 * root category.
 */
@Getter
@Setter
@NoArgsConstructor
public class BudgetCategoryDTO {
    private UUID categoryId;
    private String name;
    private String color;
    private BigDecimal budgetedSpending;
    private BigDecimal actualSpending;
    /**
     * {@code budgetedSpending - actualSpending}; negative if overspent.
     */
    private BigDecimal availableToSpend;
    /**
     * Actual spending per subcategory.
     */
    private List<BudgetSubcategoryDTO> subcategories;
}
