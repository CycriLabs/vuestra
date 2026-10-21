package com.cycrilabs.vuestra.orchestrator.core.business.command.notes.control;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.notes.entity.CreateNoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;
import com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control.AttachmentUploads;
import com.cycrilabs.vuestra.orchestrator.core.business.query.notes.control.NoteAssetsController;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Stores files of notes as attachments linked to {@code NOTES/NOTE/<noteId>}.
 */
@RequiredArgsConstructor
@RequestScoped
public class NoteAssetUploadController {
    private final AttachmentsService attachmentsService;
    private final NotesService notesService;

    /**
     * Stores the file as asset of the note; file name and MIME type of the payload are optional.
     */
    public NoteAssetDTO upload(final UUID noteId, final CreateNoteAssetDTO requestPayload,
            final UploadedFile file) throws DataNotFoundException {
        if (file == null) {
            throw new BadRequestException("A file is required");
        }
        // ensures that the note exists and is visible to the current user
        notesService.read(noteId);

        final CreateAttachmentDTO metaData = new CreateAttachmentDTO();
        metaData.setBusinessModule(BusinessModule.NOTES.name());
        metaData.setBusinessType(NoteAssetsController.BUSINESS_TYPE);
        metaData.setBusinessIdentifier(noteId.toString());
        metaData.setStatus(AttachmentStatus.PUBLISHED);
        if (requestPayload != null) {
            metaData.setDisplayName(requestPayload.getFileName());
            metaData.setOriginalName(requestPayload.getFileName());
            metaData.setMimeType(requestPayload.getMimeType());
        }

        final AttachmentDTO attachment =
                AttachmentUploads.save(attachmentsService, file, metaData);
        return NoteAssetsController.toAsset(attachment, noteId);
    }
}
