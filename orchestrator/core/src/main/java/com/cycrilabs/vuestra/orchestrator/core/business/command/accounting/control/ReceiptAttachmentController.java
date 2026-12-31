package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control.AttachmentUploadController;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@RequiredArgsConstructor
@RequestScoped
public class ReceiptAttachmentController {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentUploadController attachmentUploadController;

    /**
     * Stores the receipt as a draft. It is linked to its transaction and published by the process
     * that is started afterwards.
     */
    public AttachmentDTO uploadReceipt(final UploadedFile receipt) {
        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.ACCOUNTING.name());
        metaData.setStatus(AttachmentStatus.DRAFT);
        // TODO: use correct creator
        metaData.setCreator(authenticatedUser.getEmail());
        return attachmentUploadController.save(receipt, metaData);
    }
}
