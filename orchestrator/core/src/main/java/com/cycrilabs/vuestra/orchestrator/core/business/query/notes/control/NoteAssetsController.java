package com.cycrilabs.vuestra.orchestrator.core.business.query.notes.control;

import java.io.OutputStream;
import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentEntityLinkDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NotesService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.notes.entity.NoteAssetDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessModule;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Assets of notes (images, PDFs, ...) are stored as attachments linked to
 * {@code NOTES/NOTE/<noteId>}. Access to an asset is granted if the note is visible to the
 * current user.
 */
@RequiredArgsConstructor
@RequestScoped
public class NoteAssetsController {
    public static final String BUSINESS_TYPE = "NOTE";
    private static final int MAX_ASSETS = 1000;

    private final AttachmentsService attachmentsService;
    private final NotesService notesService;

    public ListDTO<NoteAssetDTO> readAll(final UUID noteId) throws DataNotFoundException {
        // ensures that the note exists and is visible to the current user
        notesService.read(noteId);
        final AttachmentsFilterRequestDTO filter = AttachmentsFilterRequestDTO.builder()
                .top(Integer.valueOf(MAX_ASSETS))
                .skip(Integer.valueOf(0))
                .sort(Set.of())
                .businessModule(BusinessModule.NOTES.name())
                .businessType(BUSINESS_TYPE)
                .businessIdentifier(noteId.toString())
                .build();
        final List<NoteAssetDTO> assets = attachmentsService.find(filter)
                .getData()
                .stream()
                .filter(attachment -> attachment.getStatus() != AttachmentStatus.DELETED)
                .map(attachment -> toAsset(attachment, noteId))
                .toList();
        return new ListDTO<>(assets, Long.valueOf(assets.size()));
    }

    public NoteAssetDTO read(final UUID assetId) throws DataNotFoundException {
        final AttachmentDTO attachment = attachmentsService.loadAttachment(assetId);
        final UUID noteId = attachment.getEntityLinks()
                .stream()
                .filter(NoteAssetsController::isNoteLink)
                .map(link -> parseUUID(link.getBusinessIdentifier()))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
        if (noteId == null || attachment.getStatus() == AttachmentStatus.DELETED) {
            throw new DataNotFoundException(
                    MessageFormat.format("No note asset with given ID \"{0}\" found", assetId));
        }
        // ensures that the note exists and is visible to the current user
        notesService.read(noteId);
        return toAsset(attachment, noteId);
    }

    public void write(final UUID assetId, final OutputStream outputStream)
            throws DataNotFoundException {
        attachmentsService.getAttachmentStream(assetId, outputStream);
    }

    public static NoteAssetDTO toAsset(final AttachmentDTO attachment, final UUID noteId) {
        final NoteAssetDTO asset = new NoteAssetDTO();
        asset.setId(attachment.getId());
        asset.setNoteId(noteId);
        asset.setFileName(attachment.getOriginalName() != null
                          ? attachment.getOriginalName()
                          : attachment.getDisplayName());
        asset.setMimeType(attachment.getFileType());
        asset.setSize(attachment.getSize());
        asset.setCreated(attachment.getCreated());
        return asset;
    }

    private static boolean isNoteLink(final AttachmentEntityLinkDTO link) {
        return BusinessModule.NOTES.name().equals(link.getBusinessModule())
                && BUSINESS_TYPE.equals(link.getBusinessType());
    }

    private static UUID parseUUID(final String value) {
        try {
            return UUID.fromString(value);
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }
}
