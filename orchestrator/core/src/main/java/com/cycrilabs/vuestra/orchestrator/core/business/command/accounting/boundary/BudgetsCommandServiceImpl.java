package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.boundary;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetDTO;
import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.boundary.BudgetsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateBudgetCategoryProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.UpdateBudgetProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;

@RequiredArgsConstructor
@RequestScoped
public class BudgetsCommandServiceImpl implements BudgetsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<BudgetDTO> update(final String month,
            final ProcessRequestDTO<UpdateBudgetDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.BUDGET_MONTH, month)
        );
        return processStarter.startProcess(UpdateBudgetProcess.class, request, variables);
    }

    @Override
    public ProcessResponseDTO<BudgetDTO> updateCategory(final String month,
            final UUID categoryId, final ProcessRequestDTO<UpdateBudgetCategoryDTO> request) {
        final Map<String, Object> variables = Map.ofEntries(
                Map.entry(AccountingProcessConstants.BUDGET_MONTH, month),
                Map.entry(AccountingProcessConstants.CATEGORY_ID, categoryId)
        );
        return processStarter.startProcess(UpdateBudgetCategoryProcess.class, request,
                variables);
    }
}
