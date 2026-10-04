package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;

public interface BudgetsQueryService {
    BudgetDTO read(final String month);

    BudgetSuggestionsDTO suggest(final String month);
}
