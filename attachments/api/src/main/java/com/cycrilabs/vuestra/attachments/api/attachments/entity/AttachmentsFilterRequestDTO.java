package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class AttachmentsFilterRequestDTO extends PageRequestDTO {
    /**
     * Business module the attachments were uploaded for. Unlike {@link #businessModule}, which
     * matches the entity links, it matches the attachment itself, so attachments without links
     * (e.g. documents) are found as well.
     */
    private String owningModule;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    /**
     * Only attachments with this status are returned.
     */
    private AttachmentStatus status;
    /**
     * If true, attachments with status {@link AttachmentStatus#DELETED} are not returned.
     */
    private boolean excludeDeleted;
    /**
     * Words that each must be contained in the display name, the original name, the description
     * or a tag of the attachment.
     */
    private String search;
    private DocumentType documentType;
    private String tag;
    /**
     * Prefix of the MIME type, e.g. {@code image/}.
     */
    private String fileType;
    private String contentHash;
    private UUID folderId;
    /**
     * If true, only attachments without folder are returned.
     */
    private boolean unfiled;
    /**
     * If true, only attachments without document type are returned.
     */
    private boolean unclassified;
}
