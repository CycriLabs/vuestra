package com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface BudgetsCommandService {
    ProcessResponseDTO<BudgetDTO> update(final String month,
            @NotNull @Valid final ProcessRequestDTO<UpdateBudgetDTO> payload);

    ProcessResponseDTO<BudgetDTO> updateCategory(final String month, final UUID categoryId,
            @NotNull @Valid final ProcessRequestDTO<UpdateBudgetCategoryDTO> payload);
}
