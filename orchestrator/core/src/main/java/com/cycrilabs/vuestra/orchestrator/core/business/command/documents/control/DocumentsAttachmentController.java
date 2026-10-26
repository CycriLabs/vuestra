package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.folders.boundary.DocumentFoldersService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity.DocumentConstants;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control.AttachmentUploadController;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsAttachmentController {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentUploadController attachmentUploadController;
    private final DocumentFoldersService foldersService;
    private final DocumentLookup documentLookup;

    /**
     * Stores the document as a draft. All meta data of the payload is optional: display name,
     * original name, MIME type, description, document type, tags and folder.
     */
    public AttachmentDTO upload(final CreateAttachmentDTO requestPayload,
            final UploadedFile attachment) {
        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.DOCUMENTS.name());
        metaData.setBusinessType(DocumentConstants.BUSINESS_TYPE);
        metaData.setStatus(AttachmentStatus.DRAFT);
        metaData.setCreator(authenticatedUser.getEmail());
        if (requestPayload != null) {
            metaData.setDisplayName(requestPayload.getDisplayName());
            metaData.setOriginalName(requestPayload.getOriginalName());
            metaData.setMimeType(requestPayload.getMimeType());
            metaData.setDescription(requestPayload.getDescription());
            metaData.setDocumentType(requestPayload.getDocumentType());
            metaData.setTags(requestPayload.getTags());
            metaData.setFolderId(requestPayload.getFolderId());
        }
        if (metaData.getFolderId() != null) {
            try {
                foldersService.read(metaData.getFolderId());
            } catch (final DataNotFoundException e) {
                throw new BadRequestException(MessageFormat.format(
                        "Folder with ID \"{0}\" not found.", metaData.getFolderId()));
            }
        }

        return attachmentUploadController.save(attachment, metaData);
    }

    /**
     * Stores the file as new version of the document.
     */
    public AttachmentDTO uploadVersion(final UUID id, final UploadedFile file) {
        if (documentLookup.find(id).isEmpty()) {
            throw new BadRequestException(
                    MessageFormat.format("Document with ID \"{0}\" not found.", id));
        }
        try {
            return attachmentUploadController.saveVersion(id, file,
                    authenticatedUser.getEmail());
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
    }
}
