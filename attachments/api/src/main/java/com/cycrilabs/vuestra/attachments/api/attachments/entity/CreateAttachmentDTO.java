package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotNull;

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

    /**
     * List of entity links to create for this attachment.
     * If empty or null, a single link will be created from businessModule/businessType/businessIdentifier.
     */
    private List<CreateAttachmentEntityLinkDTO> entityLinks = new ArrayList<>();
}
