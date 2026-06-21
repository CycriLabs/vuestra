package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAttachmentEntityLinkDTO {
    /**
     * The business module this link refers to (e.g., "projects", "issues").
     */
    @NotNull
    private String businessModule;
    /**
     * The business type within the module.
     */
    @NotNull
    private String businessType;
    /**
     * The business entity identifier (e.g., project ID, issue ID).
     */
    @NotNull
    private String businessIdentifier;
    /**
     * The creator of the entity link.
     */
    @NotNull
    private String creator;
}
