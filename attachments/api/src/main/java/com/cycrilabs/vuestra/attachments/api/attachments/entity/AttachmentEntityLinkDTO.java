package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
@NoArgsConstructor
public class AttachmentEntityLinkDTO extends BaseDTO {
    /**
     * Internal unique identifier of the entity link.
     */
    private UUID id;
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
}
