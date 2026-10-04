package com.cycrilabs.vuestra.accounting.api.budgets.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;

/**
 * Monthly budgets, addressed by their month in the format {@code yyyy-MM}.
 */
public interface BudgetsService {
    /**
     * Returns the budget of the month with its actual income and spending. Reading does not
     * create a budget; if nothing was planned yet, all planned amounts are empty or zero.
     */
    BudgetDTO read(String month);

    /**
     * Plans the total spending and the expected income of the month.
     */
    BudgetDTO update(String month, UpdateBudgetDTO payload);

    /**
     * Allocates part of the budget of the month to a root expense category.
     */
    BudgetDTO updateCategory(String month, UUID categoryId, UpdateBudgetCategoryDTO payload);

    BudgetSuggestionsDTO suggest(String month);
}
