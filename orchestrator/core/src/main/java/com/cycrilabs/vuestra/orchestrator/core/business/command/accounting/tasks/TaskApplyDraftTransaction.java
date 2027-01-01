package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskApplyDraftTransaction extends ServiceTask {
    private final TransactionsService transactionsService;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final ApplyDraftTransactionDTO payload =
                generalVariableAccessor.getPayload(ApplyDraftTransactionDTO.class);

        // the process reports only errors of the validating task to the caller, so the transition
        // is checked by the service there and only applied afterward
        requestExecutionContext.setValidateOnly(validateOnly);
        try {
            transactionsService.apply(payload.getTransactionId());
            if (!validateOnly) {
                generalVariableAccessor.setProcessResult(
                        transactionsService.read(payload.getTransactionId()));
            }
        } catch (final InvalidTransactionException | InvalidStatusTransitionException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }
}
