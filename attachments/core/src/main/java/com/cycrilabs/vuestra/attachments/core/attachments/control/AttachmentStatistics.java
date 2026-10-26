package com.cycrilabs.vuestra.attachments.core.attachments.control;

import java.util.List;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatisticsDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;

/**
 * Computes the figures of attachments from their status, document type and size.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AttachmentStatistics {
    /**
     * Number and size of the attachments with the same status and document type.
     */
    public record Group(AttachmentStatus status, DocumentType documentType, long count,
            long size) {
    }

    public static AttachmentStatisticsDTO of(final List<Group> groups) {
        final AttachmentStatisticsDTO result = new AttachmentStatisticsDTO();
        for (final Group group : groups) {
            result.getByStatus().merge(group.status(), Long.valueOf(group.count()), Long::sum);
            if (group.status() == AttachmentStatus.DELETED) {
                continue;
            }
            result.setCount(result.getCount() + group.count());
            result.setTotalSize(result.getTotalSize() + group.size());
            if (group.documentType() == null) {
                result.setUnclassified(result.getUnclassified() + group.count());
            } else {
                result.getByDocumentType()
                        .merge(group.documentType(), Long.valueOf(group.count()), Long::sum);
            }
        }
        return result;
    }
}
