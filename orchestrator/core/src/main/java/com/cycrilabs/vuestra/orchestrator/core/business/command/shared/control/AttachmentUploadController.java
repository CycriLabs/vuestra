package com.cycrilabs.vuestra.orchestrator.core.business.command.shared.control;

import java.io.IOException;
import java.io.InputStream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.boundary.AttachmentsService;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

/**
 * Stores uploaded files as attachments. The content is streamed from the uploaded file instead of
 * being read into memory; its SHA-256 hash is stored to find attachments with the same content.
 */
@RequiredArgsConstructor
@RequestScoped
public class AttachmentUploadController {
    /**
     * Maximum size of an uploaded file in bytes (100 MB).
     */
    public static final long MAX_SIZE = 100L * 1024 * 1024;

    private final AttachmentsService attachmentsService;

    /**
     * Saves the uploaded file. Size, original name and MIME type are taken from the upload; the
     * original name and MIME type of the meta data are only used if the upload has none. A blank
     * display name defaults to the original name.
     */
    public AttachmentDTO save(final UploadedFile file, final CreateAttachmentDTO metaData) {
        if (file == null) {
            throw new BadRequestException("A file is required");
        }
        if (file.size() > MAX_SIZE) {
            throw new ClientErrorException("The file exceeds the maximum size of 100 MB",
                    Response.Status.REQUEST_ENTITY_TOO_LARGE);
        }
        metaData.setOriginalName(firstNonBlank(file.fileName(), metaData.getOriginalName()));
        if (metaData.getOriginalName() == null) {
            throw new BadRequestException("A file name is required");
        }
        metaData.setDisplayName(
                firstNonBlank(metaData.getDisplayName(), metaData.getOriginalName()));
        metaData.setMimeType(firstNonBlank(file.mimeType(), metaData.getMimeType(),
                MediaType.APPLICATION_OCTET_STREAM));
        metaData.setSize(Long.valueOf(file.size()));
        metaData.setContentHash(ContentHashes.sha256(file));

        // the attachments service stores the content within its own transaction, so the stream
        // is consumed before it is closed
        try (InputStream content = file.open()) {
            return attachmentsService.saveAttachment(content, metaData);
        } catch (final IOException e) {
            throw new InternalServerErrorException(e);
        }
    }

    private static String firstNonBlank(final String... values) {
        for (final String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
