package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control.AttachmentUploads;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsAttachmentController {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentsService attachmentsService;

    /**
     * Stores the document; display name, original name and MIME type of the payload are optional.
     */
    public AttachmentDTO upload(final CreateAttachmentDTO requestPayload,
            final UploadedFile attachment) {
        // TODO: may be moved to a separate controller class
        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.DOCUMENTS.name());
        metaData.setBusinessType("DOCUMENT");
        metaData.setStatus(AttachmentStatus.DRAFT);
        metaData.setCreator(authenticatedUser.getEmail());
        if (requestPayload != null) {
            metaData.setDisplayName(requestPayload.getDisplayName());
            metaData.setOriginalName(requestPayload.getOriginalName());
            metaData.setMimeType(requestPayload.getMimeType());
        }

        return AttachmentUploads.save(attachmentsService, attachment, metaData);
    }
}
