package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;

/**
 * Monthly budgets, addressed by their month in the format {@code yyyy-MM}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BudgetsQueryResource {
    /**
     * Returns the budget of the month with its actual income and spending.
     */
    @GET
    @Path("{month}")
    BudgetDTO read(@PathParam("month") final String month);

    /**
     * Returns averages and medians of the past months as orientation for the budget.
     */
    @GET
    @Path("{month}/suggestions")
    BudgetSuggestionsDTO suggest(@PathParam("month") final String month);
}
