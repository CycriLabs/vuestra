package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDiscardTransaction extends ServiceTask {
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final DiscardDraftTransactionDTO payload =
                generalVariableAccessor.getPayload(DiscardDraftTransactionDTO.class);

        final UpdateTransactionDTO updateTransaction = new UpdateTransactionDTO();
        updateTransaction.setStatus(TransactionStatus.DISCARD);
        try {
            transactionsService.update(payload.getTransactionId(), updateTransaction);
            final TransactionDTO updatedTransaction =
                    transactionsService.read(payload.getTransactionId());
            generalVariableAccessor.setProcessResult(updatedTransaction);
        } catch (final DataNotFoundException e) {
            // TODO
        }
    }
}
