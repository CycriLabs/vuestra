package com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.boundary.BudgetsService;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.BudgetsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.accounting.control.AccountAccess;

@RequiredArgsConstructor
@RequestScoped
public class BudgetsQueryServiceImpl implements BudgetsQueryService {
    private final AccountAccess accountAccess;
    private final BudgetsService service;

    @Override
    public BudgetDTO read(final String month) {
        return service.read(month, accountAccess.context());
    }

    @Override
    public BudgetSuggestionsDTO suggest(final String month) {
        return service.suggest(month, accountAccess.context());
    }
}
