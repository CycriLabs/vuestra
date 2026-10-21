package com.cycrilabs.vuestra.attachments.api.attachments.entity;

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
}
