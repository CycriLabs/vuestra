package com.cycrilabs.vuestra.attachments.core.attachments.control;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;

/**
 * Resolves the status related criteria of an {@link AttachmentsFilterRequestDTO} into the set of
 * statuses an attachment may have to be returned.
 */
public final class AttachmentStatusFilter {
    private AttachmentStatusFilter() {
    }

    /**
     * @return the allowed statuses, or empty if attachments of any status are returned; the set
     *         itself is empty if the criteria exclude each other
     */
    public static Optional<Set<AttachmentStatus>> allowedStatuses(
            final AttachmentsFilterRequestDTO filter) {
        if (Objects.isNull(filter.getStatus()) && !filter.isExcludeDeleted()) {
            return Optional.empty();
        }

        final Set<AttachmentStatus> statuses = Objects.isNull(filter.getStatus())
                                               ? EnumSet.allOf(AttachmentStatus.class)
                                               : EnumSet.of(filter.getStatus());
        if (filter.isExcludeDeleted()) {
            statuses.remove(AttachmentStatus.DELETED);
        }
        return Optional.of(statuses);
    }
}
