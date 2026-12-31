package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

/**
 * Links the receipt to the transaction in the process result and publishes it.
 */
@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateAttachmentMetadata extends ServiceTask {
    private final AttachmentsService attachmentsService;

    @Override
    protected void execute() throws Exception {
        final UUID attachmentId =
                getVariable(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, UUID.class);
        final TransactionDTO transaction =
                getVariable(ProcessConstants.PROCESS_RESULT, TransactionDTO.class);

        // TODO: could be useful to add the account as a related entity as well here as soon as
        // https://github.com/CycriLabs/attachments/issues/2 is implemented
        final UpdateAttachmentDTO payload = new UpdateAttachmentDTO();
        payload.setBusinessType(BusinessEntity.ACCOUNT_TRANSACTION.name());
        payload.setBusinessIdentifier(transaction.getId().toString());
        payload.setStatus(AttachmentStatus.PUBLISHED);
        attachmentsService.updateMetadata(attachmentId, payload);
    }
}
