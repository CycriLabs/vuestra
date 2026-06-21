package com.cycrilabs.vuestra.attachments.api.attachments.entity;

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

    /**
     * List of entity links associated with this attachment.
     * Allows the attachment to be linked to multiple business entities.
     */
    private List<AttachmentEntityLinkDTO> entityLinks = new ArrayList<>();
}
