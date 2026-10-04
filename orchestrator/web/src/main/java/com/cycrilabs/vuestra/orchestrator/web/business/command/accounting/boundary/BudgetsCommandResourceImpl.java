package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.BudgetsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary.BudgetsCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class BudgetsCommandResourceImpl implements BudgetsCommandResource {
    private final BudgetsCommandService service;

    @Override
    public ProcessResponseDTO<BudgetDTO> update(final String month,
            final ProcessRequestDTO<UpdateBudgetDTO> request) {
        return service.update(month, request);
    }

    @Override
    public ProcessResponseDTO<BudgetDTO> updateCategory(final String month,
            final UUID categoryId, final ProcessRequestDTO<UpdateBudgetCategoryDTO> request) {
        return service.updateCategory(month, categoryId, request);
    }
}
