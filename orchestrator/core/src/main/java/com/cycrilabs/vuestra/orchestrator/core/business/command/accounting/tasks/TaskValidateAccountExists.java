package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskValidateAccountExists extends ServiceTask {
    private final AccountsService accountsService;

    @Override
    protected void execute() throws Exception {
        final UUID accountId = getVariable(AccountingProcessConstants.ACCOUNT_ID, UUID.class);
        try {
            final AccountDTO account = accountsService.read(accountId, AccessContext.system());
            assert account != null : "Account not found but no exception thrown by service";
        } catch (final NotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("Account with ID \"{0}\" not found.", accountId));
        }
    }
}
