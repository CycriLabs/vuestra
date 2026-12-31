package com.cycrilabs.vuestra.attachments.api.attachments.boundary;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.CreateAttachmentVersionDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.InvalidStatusTransition;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.TagDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.UpdateAttachmentDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AttachmentsService {
    ListDTO<AttachmentDTO> find(AttachmentsFilterRequestDTO filter);

    AttachmentDTO saveAttachment(InputStream attachment, CreateAttachmentDTO payload);

    AttachmentDTO loadAttachment(UUID id) throws DataNotFoundException;

    AttachmentDTO updateMetadata(UUID id, UpdateAttachmentDTO payload) throws DataNotFoundException,
            InvalidStatusTransition;

    /**
     * Checks whether the attachment may change from its current status to the given one.
     */
    boolean isValidStatusTransition(UUID id, AttachmentStatus status) throws DataNotFoundException;

    void getAttachmentStream(UUID id, OutputStream outputStream) throws DataNotFoundException;

    InputStream loadAttachmentBlob(UUID id) throws DataNotFoundException;

    /**
     * Soft-deletes the attachment by setting its status to {@code DELETED}; the binary is kept.
     * Deleting an already deleted attachment is a no-op.
     */
    void delete(UUID id) throws DataNotFoundException;

    /**
     * Removes the attachment for good, whatever its status is: with its current content, all
     * previous versions, its entity links and its tags. This cannot be undone, except by a
     * rollback of the transaction of the caller.
     */
    void deletePermanently(UUID id) throws DataNotFoundException;

    /**
     * Replaces the content of the attachment. The current content is kept as a previous version
     * and the version number is incremented.
     */
    AttachmentDTO saveVersion(UUID id, InputStream content, CreateAttachmentVersionDTO payload)
            throws DataNotFoundException;

    /**
     * Makes the content of a previous version current again. The version stays in the history
     * and its content is copied to a new version, so both can be deleted independently.
     *
     * @param creator
     *         user who restores the version, {@code null} for the authenticated user
     */
    AttachmentDTO restoreVersion(UUID id, int version, String creator)
            throws DataNotFoundException;

    /**
     * @return the previous versions of the attachment, newest first
     */
    List<AttachmentVersionDTO> readVersions(UUID id) throws DataNotFoundException;

    AttachmentVersionDTO loadVersion(UUID id, int version) throws DataNotFoundException;

    void getVersionStream(UUID id, int version, OutputStream outputStream)
            throws DataNotFoundException;

    /**
     * Counts the tags of the attachments of the given business module that are not deleted.
     *
     * @return the tags, most used first, then by name
     */
    List<TagDTO> readTags(String businessModule);

    /**
     * Computes the figures of the attachments of the given business module.
     */
    AttachmentStatisticsDTO readStatistics(String businessModule);
}
