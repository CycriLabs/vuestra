package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAttachmentDTO {
    private String creator;
    @NotNull
    private String businessModule;
    private String businessType;
    private String businessIdentifier;
    @NotNull
    private String displayName;
    @NotNull
    private String mimeType;
    @NotNull
    private AttachmentStatus status;
    /**
     * Original file name of the uploaded file. Optional; a placeholder is stored if not given.
     */
    private String originalName;
    /**
     * Size of the uploaded file in bytes. Optional; a placeholder is stored if not given.
     */
    private Long size;
    @Size(max = 10000)
    private String description;
    private DocumentType documentType;
    /**
     * Tags of the attachment; they are trimmed, lower-cased and stripped of a leading '#'.
     */
    private List<String> tags = new ArrayList<>();
    /**
     * SHA-256 hash (hex) of the content. Optional; computed by the caller that has the content at
     * hand.
     */
    @Size(max = 64)
    private String contentHash;
    /**
     * Folder to file the attachment in. Optional.
     */
    private UUID folderId;

    /**
     * List of entity links to create for this attachment.
     * If empty or null, a single link will be created from businessModule/businessType/businessIdentifier.
     */
    private List<CreateAttachmentEntityLinkDTO> entityLinks = new ArrayList<>();
}
