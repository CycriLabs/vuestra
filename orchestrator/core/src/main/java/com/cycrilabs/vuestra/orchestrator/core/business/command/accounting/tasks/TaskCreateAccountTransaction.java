package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateAccountTransaction extends ServiceTask {
    private final AccountsService accountsService;
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID accountId =
                generalVariableAccessor.getVariable(AccountingProcessConstants.ACCOUNT_ID,
                        UUID.class);
        final CreateTransactionDTO payload =
                generalVariableAccessor.getPayload(CreateTransactionDTO.class);
        payload.setCreator(generalVariableAccessor.getCreator());

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                throw new ProcessValidationError(validationResult);
            }

            try {
                final AccountDTO account = accountsService.read(accountId, AccessContext.system());
                assert account != null : "Account not found but no exception thrown by service";
            } catch (final NotFoundException e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Account with ID \"{0}\" not found.", accountId));
            }
        }

        if (!validateOnly) {
            final TransactionDTO transaction = transactionsService.create(accountId, payload);
            generalVariableAccessor.setProcessResult(transaction);
        }
    }
}
