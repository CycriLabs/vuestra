package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.entity.SharedProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateAttachmentMetadata extends ServiceTask {
    private final AttachmentsService attachmentsService;

    @Override
    protected void execute() throws Exception {
        final UUID attachmentId =
                getVariable(AccountingProcessConstants.RECEIPT_ATTACHMENT_ID, UUID.class);
        final String businessType = getVariable(SharedProcessConstants.BUSINESS_TYPE, String.class);
        final String businessIdentifier =
                getVariable(SharedProcessConstants.BUSINESS_IDENTIFIER, String.class);
        final AttachmentStatus updateAttachmentStatus =
                getVariable(AccountingProcessConstants.UPDATE_ATTACHMENT_STATUS,
                        AttachmentStatus.class);

        // TODO: could be useful to add the account as a related entity as well here as soon as
        // https://github.com/CycriLabs/attachments/issues/2 is implemented
        final UpdateAttachmentDTO payload = new UpdateAttachmentDTO();
        payload.setBusinessType(businessType);
        payload.setBusinessIdentifier(businessIdentifier);
        payload.setStatus(updateAttachmentStatus);

        final AttachmentDTO updateAttachment =
                attachmentsService.updateMetadata(attachmentId, payload);
    }
}
