package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.UpdateTransactionAttributesDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.utility.json.JsonUtil;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateTransaction extends ServiceTask {
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID accountId = getVariable(AccountingProcessConstants.ACCOUNT_ID, UUID.class);
        final UUID transactionId =
                getVariable(AccountingProcessConstants.TRANSACTION_ID, UUID.class);
        final UpdateTransactionAttributesDTO payload =
                generalVariableAccessor.getPayload(UpdateTransactionAttributesDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                Log.infof("Validation failed: %s", JsonUtil.toJson(validationResult));
                throw new ProcessValidationError(validationResult);
            }

            try {
                final TransactionDTO transaction = transactionsService.read(transactionId);
                if (!transaction.getAccountId().equals(accountId)) {
                    throw new NotFoundException();
                }
            } catch (final NotFoundException e) {
                throw new ProcessValidationError(MessageFormat.format(
                        "Transaction with ID \"{0}\" not found in account \"{1}\".",
                        transactionId, accountId));
            }
        }

        if (!validateOnly) {
            final UpdateTransactionDTO update = new UpdateTransactionDTO();
            update.setCategoryId(payload.getCategoryId());
            update.setMerchantId(payload.getMerchantId());
            update.setClearCategory(payload.isClearCategory());
            update.setClearMerchant(payload.isClearMerchant());
            try {
                transactionsService.update(transactionId, update);
            } catch (final Exception e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Could not update transaction: {0}",
                                e.getMessage()));
            }
            generalVariableAccessor.setProcessResult(transactionsService.read(transactionId));
        }
    }
}
