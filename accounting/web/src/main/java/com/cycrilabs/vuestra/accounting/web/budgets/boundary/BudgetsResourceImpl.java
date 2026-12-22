package com.cycrilabs.vuestra.accounting.web.budgets.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.boundary.BudgetsService;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.client.rest.budgets.boundary.BudgetsResource;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;

@RequiredArgsConstructor
@RequestScoped
public class BudgetsResourceImpl implements BudgetsResource {
    /**
     * The standalone resources know nothing about the user's person and organizations, so they
     * only see accounts visible to all authenticated users; the platform uses the orchestrator.
     */
    private static final AccessContext ACCESS_CONTEXT = AccessContext.of(null, List.of());
    private final BudgetsService controller;

    @Override
    public BudgetDTO read(final String month) {
        try {
            return controller.read(month, ACCESS_CONTEXT);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public BudgetDTO update(final String month, final UpdateBudgetDTO payload) {
        try {
            return controller.update(month, payload, ACCESS_CONTEXT);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public BudgetDTO updateCategory(final String month, final UUID categoryId,
            final UpdateBudgetCategoryDTO payload) {
        try {
            return controller.updateCategory(month, categoryId, payload, ACCESS_CONTEXT);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }

    @Override
    public BudgetSuggestionsDTO suggest(final String month) {
        try {
            return controller.suggest(month, ACCESS_CONTEXT);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
