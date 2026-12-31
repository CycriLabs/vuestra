package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * Partial update of the meta data of an attachment. Fields that are {@code null} remain
 * unchanged.
 */
@Getter
@Setter
public class UpdateAttachmentDTO {
    /**
     * Business type of the entity to link the attachment to, within the business module of the
     * attachment. A link is only added if {@link #businessIdentifier} is given as well; existing
     * links are kept.
     */
    private String businessType;
    private String businessIdentifier;
    private AttachmentStatus status;
    @Size(max = 255)
    private String displayName;
    /**
     * New description; a blank description removes it.
     */
    @Size(max = 10000)
    private String description;
    private DocumentType documentType;
    /**
     * If set, the document type is removed.
     */
    private boolean clearDocumentType;
    /**
     * If given, the tags replace all tags of the attachment.
     */
    private List<String> tags;
    /**
     * Folder to move the attachment to.
     */
    private UUID folderId;
    /**
     * If set, the attachment is removed from its folder.
     */
    private boolean clearFolder;
}
