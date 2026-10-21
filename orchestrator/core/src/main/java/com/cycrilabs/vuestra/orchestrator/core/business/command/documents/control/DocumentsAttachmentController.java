package com.cycrilabs.vuestra.orchestrator.core.business.command.documents.control;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control.NoteAssetUploadController;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@RequiredArgsConstructor
@RequestScoped
public class DocumentsAttachmentController {
    private final AuthenticatedUser authenticatedUser;
    private final AttachmentsService attachmentsService;

    public AttachmentDTO upload(final CreateAttachmentDTO requestPayload,
            final InputStream attachment) {
        // the file is read into memory to determine its size
        final byte[] content = readLimited(attachment);

        // TODO: may be moved to a separate controller class
        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.DOCUMENTS.name());
        metaData.setBusinessType("DOCUMENT");
        metaData.setStatus(AttachmentStatus.DRAFT);
        metaData.setCreator(authenticatedUser.getEmail());
        metaData.setDisplayName(requestPayload.getDisplayName());
        metaData.setOriginalName(isBlank(requestPayload.getOriginalName())
                                 ? requestPayload.getDisplayName()
                                 : requestPayload.getOriginalName());
        metaData.setMimeType(requestPayload.getMimeType());
        metaData.setSize(Long.valueOf(content.length));

        return attachmentsService.saveAttachment(new ByteArrayInputStream(content), metaData);
    }

    private static byte[] readLimited(final InputStream file) {
        try (file) {
            final byte[] content = file.readNBytes(NoteAssetUploadController.MAX_SIZE + 1);
            if (content.length > NoteAssetUploadController.MAX_SIZE) {
                throw new ClientErrorException("The file exceeds the maximum size of 100 MB",
                        Response.Status.REQUEST_ENTITY_TOO_LARGE);
            }
            return content;
        } catch (final IOException e) {
            throw new InternalServerErrorException(e);
        }
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }
}
