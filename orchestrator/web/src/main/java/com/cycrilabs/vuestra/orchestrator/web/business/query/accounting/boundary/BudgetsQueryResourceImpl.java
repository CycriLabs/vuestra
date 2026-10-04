package com.cycrilabs.vuestra.orchestrator.web.business.query.accounting.boundary;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary.BudgetsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary.BudgetsQueryResource;

@RequiredArgsConstructor
@RequestScoped
public class BudgetsQueryResourceImpl implements BudgetsQueryResource {
    private final BudgetsQueryService service;

    @Override
    public BudgetDTO read(final String month) {
        try {
            return service.read(month);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public BudgetSuggestionsDTO suggest(final String month) {
        try {
            return service.suggest(month);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
