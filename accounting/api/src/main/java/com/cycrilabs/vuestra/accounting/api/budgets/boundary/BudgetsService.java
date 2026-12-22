package com.cycrilabs.vuestra.accounting.api.budgets.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;

/**
 * Monthly budgets, addressed by their month in the format {@code yyyy-MM}.
 */
/**
 * Budgets are shared by all users. Their actual amounts and suggestions only count the accounts
 * the context may read, so they can differ between users.
 */
public interface BudgetsService {
    /**
     * Returns the budget of the month with its actual income and spending. Reading does not
     * create a budget; if nothing was planned yet, all planned amounts are empty or zero.
     */
    BudgetDTO read(String month, AccessContext context);

    /**
     * Plans the total spending and the expected income of the month.
     */
    BudgetDTO update(String month, UpdateBudgetDTO payload, AccessContext context);

    /**
     * Allocates part of the budget of the month to a root expense category.
     */
    BudgetDTO updateCategory(String month, UUID categoryId, UpdateBudgetCategoryDTO payload,
            AccessContext context);

    BudgetSuggestionsDTO suggest(String month, AccessContext context);
}
