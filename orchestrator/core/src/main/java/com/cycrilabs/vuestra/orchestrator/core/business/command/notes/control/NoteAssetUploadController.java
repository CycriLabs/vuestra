package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity.CreateNoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.core.business.query.notes.control.NoteAssetsController;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Stores files of notes as attachments linked to {@code NOTES/NOTE/<noteId>}.
 */
@RequiredArgsConstructor
@RequestScoped
public class NoteAssetUploadController {
    /**
     * Maximum size of a single asset in bytes (100 MB).
     */
    public static final int MAX_SIZE = 100 * 1024 * 1024;

    private final AttachmentsService attachmentsService;
    private final NotesService notesService;

    public NoteAssetDTO upload(final UUID noteId, final CreateNoteAssetDTO requestPayload,
            final InputStream file) throws DataNotFoundException {
        if (requestPayload == null || isBlank(requestPayload.getFileName())
                || isBlank(requestPayload.getMimeType()) || file == null) {
            throw new BadRequestException("File, file name and MIME type are required");
        }
        // ensures that the note exists and is visible to the current user
        notesService.read(noteId);

        // the file is read into memory to determine its size
        final byte[] content = readLimited(file);

        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.NOTES.name());
        metaData.setBusinessType(NoteAssetsController.BUSINESS_TYPE);
        metaData.setBusinessIdentifier(noteId.toString());
        metaData.setStatus(AttachmentStatus.PUBLISHED);
        metaData.setDisplayName(requestPayload.getFileName());
        metaData.setOriginalName(requestPayload.getFileName());
        metaData.setMimeType(requestPayload.getMimeType());
        metaData.setSize(Long.valueOf(content.length));

        final AttachmentDTO attachment =
                attachmentsService.saveAttachment(new ByteArrayInputStream(content), metaData);
        return NoteAssetsController.toAsset(attachment, noteId);
    }

    private static byte[] readLimited(final InputStream file) {
        try (file) {
            final byte[] content = file.readNBytes(MAX_SIZE + 1);
            if (content.length > MAX_SIZE) {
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
