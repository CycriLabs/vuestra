package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * Meta data of new content of an attachment.
 */
@Getter
@Setter
public class CreateAttachmentVersionDTO {
    /**
     * Uploader of the content; defaults to the authenticated user.
     */
    private String creator;
    @NotNull
    private String originalName;
    @NotNull
    private String mimeType;
    private long size;
    @Size(max = 64)
    private String contentHash;
}
