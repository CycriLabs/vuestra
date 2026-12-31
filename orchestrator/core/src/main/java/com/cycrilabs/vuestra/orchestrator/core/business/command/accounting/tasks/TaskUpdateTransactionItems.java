package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.accounts.boundary.AccountsService;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionItemDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateTransactionItems extends ServiceTask {
    private final AccountsService accountsService;
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final AttachReceiptDTO payload = generalVariableAccessor.getPayload(AttachReceiptDTO.class);
        final CreateTransactionDTO createTransaction =
                getVariable(AccountingProcessConstants.CREATE_ACCOUNT_TRANSACTION,
                        CreateTransactionDTO.class);

        final List<CreateTransactionItemDTO> items = createTransaction.getItems();

        final UpdateTransactionDTO updateTransaction = new UpdateTransactionDTO();
        updateTransaction.setItems(items.stream()
                .map(item -> {
                    final UpdateTransactionItemDTO update = new UpdateTransactionItemDTO();
                    update.setAmount(item.getAmount());
                    update.setDescription(item.getDescription());
                    update.setCategoryId(item.getCategoryId());
                    return update;
                })
                .toList());

        try {
            transactionsService.update(payload.getTransactionId(), updateTransaction);
        } catch (final InvalidTransactionException e) {
            // the transaction is already marked for rollback, so the process cannot end with a
            // validation error
            throw new BadRequestException(e.getMessage());
        } catch (final Exception e) {
            Log.errorf("Failed to update transaction items for transaction ID {}: {}",
                    payload.getTransactionId(), e.getMessage(), e);
            throw new ProcessValidationError(MessageFormat.format(
                            "Failed to update transaction items for transaction ID \"{0}\": {1}",
                            payload.getTransactionId(), e.getMessage()));
        }

        generalVariableAccessor.setProcessResult(
                transactionsService.read(payload.getTransactionId()));
    }
}
