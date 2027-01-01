package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateDraftTransaction extends ServiceTask {
    private final TransactionsService transactionsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UpdateDraftTransactionDTO payload =
                generalVariableAccessor.getPayload(UpdateDraftTransactionDTO.class);

        // the process reports only errors of the validating task to the caller, so the service
        // checks the rules there and changes the draft only afterward
        requestExecutionContext.setValidateOnly(validateOnly);
        try {
            transactionsService.updateDraft(payload);
        } catch (final InvalidTransactionException e) {
            if (!validateOnly) {
                throw e;
            }
            throw new ProcessValidationError(e.getMessage());
        }
        if (!validateOnly) {
            generalVariableAccessor.setProcessResult(
                    transactionsService.read(payload.getTransactionId()));
        }
    }
}
