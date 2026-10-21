package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.AttachReceiptDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskValidateReceiptlessTransactionExistence extends ServiceTask {
    private final AttachmentsService attachmentsService;
    private final TransactionsService transactionsService;

    @Override
    protected void execute() throws Exception {
        final AttachReceiptDTO payload = generalVariableAccessor.getPayload(AttachReceiptDTO.class);

        try {
            final TransactionDTO transaction = transactionsService.read(payload.getTransactionId());
            assert transaction != null : "Transaction not found but no exception thrown by service";
        } catch (final NotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("Transaction with ID \"{0}\" not found.",
                            payload.getTransactionId()));
        }

        final ListDTO<AttachmentDTO> attachments =
                attachmentsService.find(AttachmentsFilterRequestDTO.builder()
                        .businessModule(BusinessModule.ACCOUNTING.name())
                        .businessType(BusinessEntity.ACCOUNT_TRANSACTION.name())
                        .businessIdentifier(payload.getTransactionId().toString())
                        .excludeDeleted(true)
                        .top(Integer.valueOf(1))
                        .build());
        if (attachments.getMeta().getTotalCount().longValue() > 0) {
            throw new ProcessValidationError(
                    MessageFormat.format("Transaction with ID \"{0}\" already has a receipt.",
                            payload.getTransactionId()));
        }
    }
}
