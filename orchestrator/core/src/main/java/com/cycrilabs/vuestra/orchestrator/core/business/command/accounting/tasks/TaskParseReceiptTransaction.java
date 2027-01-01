package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.nexus.api.receipts.boundary.ReceiptsService;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.InvalidReceiptException;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control.ReceiptTransactions;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskParseReceiptTransaction extends ServiceTask {
    private final AttachmentsService attachmentsService;
    private final ReceiptsService receiptsService;

    @Override
    protected void execute() throws Exception {
        final UUID attachmentId =
                getVariable(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, UUID.class);

        // TODO
        try (final InputStream inputStream = attachmentsService.loadAttachmentBlob(attachmentId)) {
            final ReceiptDTO receipt = receiptsService.parse(inputStream);
            final CreateTransactionDTO createTransaction =
                    ReceiptTransactions.toDraft(receipt, LocalDate.now());

            setVariable(AccountingProcessConstants.CREATE_ACCOUNT_TRANSACTION, createTransaction);
        } catch (final InvalidReceiptException e) {
            // the transaction is already marked for rollback, so the process cannot end with a
            // validation error
            throw new BadRequestException(e.getMessage());
        } catch (final IOException e) {
            throw new ProcessValidationError( "Could not parse file.");
        }
    }
}
