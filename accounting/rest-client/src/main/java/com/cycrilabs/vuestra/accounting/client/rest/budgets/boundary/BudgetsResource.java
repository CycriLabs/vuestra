package com.cycrilabs.vuestra.accounting.client.rest.budgets.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetSuggestionsDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;

/**
 * Monthly budgets, addressed by their month in the format {@code yyyy-MM}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BudgetsResource {
    @GET
    @Path("{month}")
    BudgetDTO read(@PathParam("month") final String month);

    @PATCH
    @Path("{month}")
    BudgetDTO update(@PathParam("month") final String month,
            @NotNull @Valid final UpdateBudgetDTO payload);

    @PATCH
    @Path("{month}/categories/{categoryId}")
    BudgetDTO updateCategory(@PathParam("month") final String month,
            @PathParam("categoryId") final UUID categoryId,
            @NotNull @Valid final UpdateBudgetCategoryDTO payload);

    @GET
    @Path("{month}/suggestions")
    BudgetSuggestionsDTO suggest(@PathParam("month") final String month);
}
