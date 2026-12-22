package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DiscardDraftTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskValidateTransaction extends ServiceTask {
    private final AccountsService accountsService;
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final UUID accountId = getVariable(AccountingProcessConstants.ACCOUNT_ID, UUID.class);
        final DiscardDraftTransactionDTO payload =
                generalVariableAccessor.getPayload(DiscardDraftTransactionDTO.class);

        try {
            final AccountDTO account = accountsService.read(accountId, AccessContext.system());
            assert account != null : "Account not found but no exception thrown by service";
        } catch (final NotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("Account with ID \"{0}\" not found.", accountId));
        }

        try {
            final UUID id = payload.getTransactionId();
            final TransactionDTO transaction = transactionsService.read(id);
            assert transaction != null : "Transaction not found but no exception thrown by service";

            if (transaction.getStatus() != TransactionStatus.DRAFT) {
                throw new ProcessValidationError(
                        MessageFormat.format("Transaction with ID \"{0}\" is not a draft.", id));
            }
        } catch (final NotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("Transaction with ID \"{0}\" not found.",
                            payload.getTransactionId()));
        }
    }
}
