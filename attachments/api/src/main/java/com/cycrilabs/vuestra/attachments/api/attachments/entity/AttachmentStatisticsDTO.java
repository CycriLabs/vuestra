package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.util.EnumMap;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Figures of the attachments of a business module. Deleted attachments are only counted in
 * {@link #byStatus}.
 */
@Getter
@Setter
@NoArgsConstructor
public class AttachmentStatisticsDTO {
    /**
     * Number of attachments that are not deleted.
     */
    private long count;
    /**
     * Size in bytes of the attachments that are not deleted.
     */
    private long totalSize;
    private Map<AttachmentStatus, Long> byStatus = new EnumMap<>(AttachmentStatus.class);
    private Map<DocumentType, Long> byDocumentType = new EnumMap<>(DocumentType.class);
    /**
     * Number of attachments that are not deleted and have no document type.
     */
    private long unclassified;
}
