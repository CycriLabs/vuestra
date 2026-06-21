package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.io.InputStream;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentMultipartFormDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@RequiredArgsConstructor
@RequestScoped
public class ReceiptAttachmentController {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentsService attachmentsService;

    public AttachmentDTO uploadReceipt(
            final String displayName,
            final String mimeType,
            final InputStream attachment
    ) {
        // TODO: may be moved to a separate controller class
        final CreateAttachmentMultipartFormDTO payload = new CreateAttachmentMultipartFormDTO();
        payload.setAttachment(attachment);
        payload.setPayload(new CreateAttachmentDTO());
        payload.getPayload().setBusinessModule(BusinessModule.ACCOUNTING.name());
        payload.getPayload().setStatus(AttachmentStatus.DRAFT);
        // TODO: use correct creator
        payload.getPayload().setCreator(authenticatedUser.getEmail());
        payload.getPayload().setMimeType(mimeType);
        payload.getPayload().setDisplayName(displayName);
        return attachmentsService.saveAttachment(payload.getAttachment(), payload.getPayload());
    }
}
