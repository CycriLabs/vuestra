package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAttachmentDTO {
    private String businessType;
    private String businessIdentifier;
    private AttachmentStatus status;
}
