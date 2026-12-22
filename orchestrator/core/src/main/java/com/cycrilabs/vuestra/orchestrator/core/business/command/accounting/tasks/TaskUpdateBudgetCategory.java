package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.budgets.boundary.BudgetsService;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.BudgetDTO;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.UpdateBudgetCategoryDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.CurrentAccessContext;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateBudgetCategory extends ServiceTask {
    private final BudgetsService budgetsService;
    private final CurrentAccessContext currentAccessContext;

    @Override
    protected void execute() {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String month = getVariable(AccountingProcessConstants.BUDGET_MONTH, String.class);
        final UUID categoryId =
                getVariable(AccountingProcessConstants.CATEGORY_ID, UUID.class);
        final UpdateBudgetCategoryDTO payload = generalVariableAccessor.getPayload(UpdateBudgetCategoryDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }
            return;
        }

        try {
            final BudgetDTO budget = budgetsService.updateCategory(month, categoryId, payload,
                    currentAccessContext.get());
            generalVariableAccessor.setProcessResult(budget);
        } catch (final InvalidBudgetException | MissingExchangeRateException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
