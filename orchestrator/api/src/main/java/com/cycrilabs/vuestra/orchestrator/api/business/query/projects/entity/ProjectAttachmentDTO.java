package com.cycrilabs.vuestra.orchestrator.api.business.query.projects.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A file attached to a project or an issue.
 */
@Getter
@Setter
@NoArgsConstructor
public class ProjectAttachmentDTO {
    /**
     * ID of the underlying attachment.
     */
    private UUID id;
    private String displayName;
    private String originalName;
    private String mimeType;
    private long size;
    private String creator;
    private LocalDateTime created;
}
