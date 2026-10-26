package com.cycrilabs.vuestra.orchestrator.api.business.command.documents.entity;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;

/**
 * Partial update of a document. Fields that are {@code null} remain unchanged.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateDocumentDTO {
    @Size(max = 255)
    private String displayName;
    /**
     * New description; a blank description removes it.
     */
    @Size(max = 10000)
    private String description;
    private DocumentType documentType;
    /**
     * If set, the document type is removed.
     */
    private boolean clearDocumentType;
    /**
     * If given, the tags replace all tags of the document.
     */
    private List<@Size(max = 255) String> tags;
    private UUID folderId;
    /**
     * If set, the document is removed from its folder.
     */
    private boolean clearFolder;
    /**
     * New status; it must be reachable from the current one.
     */
    private AttachmentStatus status;
}
