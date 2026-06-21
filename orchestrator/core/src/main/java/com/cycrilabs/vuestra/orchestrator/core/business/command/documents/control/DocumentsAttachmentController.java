package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import java.io.InputStream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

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
public class DocumentsAttachmentController {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentsService attachmentsService;

    public AttachmentDTO upload(final CreateAttachmentDTO requestPayload,
            final InputStream attachment) {
        // TODO: may be moved to a separate controller class
        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.DOCUMENTS.name());
        metaData.setBusinessType("DOCUMENT");
        metaData.setStatus(AttachmentStatus.DRAFT);
        metaData.setCreator(authenticatedUser.getEmail());
        metaData.setDisplayName(requestPayload.getDisplayName());
        metaData.setMimeType(requestPayload.getMimeType());

        final CreateAttachmentMultipartFormDTO payload = new CreateAttachmentMultipartFormDTO();
        payload.setAttachment(attachment);
        payload.setPayload(metaData);
        return attachmentsService.saveAttachment(payload.getAttachment(), payload.getPayload());
    }
}
