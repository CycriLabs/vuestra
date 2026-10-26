package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class AttachmentDTO extends BaseDTO {
    /**
     * Internal unique identifier of the attachment. Can be used to reference the attachment in the
     * system.
     */
    private UUID id;
    private String displayName;
    private String originalName;
    private String fileType;
    private long size;
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    private AttachmentStatus status;
    private String description;
    private DocumentType documentType;
    /**
     * Normalized tags in alphabetical order.
     */
    private List<String> tags = new ArrayList<>();
    /**
     * SHA-256 hash (hex) of the content, if known. Attachments with the same hash have the same
     * content.
     */
    private String contentHash;
    /**
     * Folder the attachment is filed in, if any.
     */
    private UUID folderId;
    /**
     * Number of the current version of the content, starting with 1.
     */
    private int version;
    /**
     * User who uploaded the current version of the content.
     */
    private String contentCreator;
    /**
     * Time the current version of the content was uploaded.
     */
    private LocalDateTime contentCreated;

    /**
     * List of entity links associated with this attachment.
     * Allows the attachment to be linked to multiple business entities.
     */
    private List<AttachmentEntityLinkDTO> entityLinks = new ArrayList<>();
}
