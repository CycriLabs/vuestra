package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

/**
 * Plans monthly budgets, addressed by their month in the format {@code yyyy-MM}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BudgetsCommandResource {
    /**
     * Plans the total spending and the expected income of the month.
     */
    @PATCH
    @Path("{month}")
    ProcessResponseDTO<BudgetDTO> update(@PathParam("month") final String month,
            @NotNull @Valid final ProcessRequestDTO<UpdateBudgetDTO> payload);

    /**
     * Allocates part of the budget to a root expense category.
     */
    @PATCH
    @Path("{month}/categories/{categoryId}")
    ProcessResponseDTO<BudgetDTO> updateCategory(@PathParam("month") final String month,
            @PathParam("categoryId") final UUID categoryId,
            @NotNull @Valid final ProcessRequestDTO<UpdateBudgetCategoryDTO> payload);
}
