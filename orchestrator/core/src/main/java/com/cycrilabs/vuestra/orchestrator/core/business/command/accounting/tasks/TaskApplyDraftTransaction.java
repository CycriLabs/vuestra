package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.Optional;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import org.cibseven.bpm.engine.delegate.BpmnError;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.ApplyDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskApplyDraftTransaction extends ServiceTask {
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final ApplyDraftTransactionDTO payload =
                generalVariableAccessor.getPayload(ApplyDraftTransactionDTO.class);
        // ExecutionParamDTO.builder()
        //                        .validateOnly(Optional.ofNullable(Boolean.valueOf(validateOnly))
        //                                .orElse(Boolean.FALSE)
        //                                .booleanValue())
        //                        .build()
        // TODO: Must be added to the service layer
        transactionsService.apply(payload.getTransactionId());
        final TransactionDTO updatedTransaction = transactionsService
                .read(payload.getTransactionId());
        generalVariableAccessor.setProcessResult(updatedTransaction);
    }
}
