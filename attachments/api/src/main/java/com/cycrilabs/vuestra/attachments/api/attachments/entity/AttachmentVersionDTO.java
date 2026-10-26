package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A previous version of the content of an attachment. The current version is the attachment
 * itself.
 */
@Getter
@Setter
@NoArgsConstructor
public class AttachmentVersionDTO {
    private UUID id;
    private int version;
    private String originalName;
    private String fileType;
    private long size;
    private String contentHash;
    /**
     * User who uploaded the content of this version.
     */
    private String creator;
    /**
     * Time the content of this version was uploaded.
     */
    private LocalDateTime created;
}
