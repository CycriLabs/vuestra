package com.cycrilabs.vuestra.attachments.core.attachments.control;

import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.core.attachments.entity.Attachment;

/**
 * Attachment state transition validator that validates if an attachment state transition is
 * allowed.
 */
@RequestScoped
public class AttachmentStatusTransitionValidator {
    private static final Map<AttachmentStatus, Set<AttachmentStatus>> TRANSITION_RULES =
            Map.ofEntries(
                    Map.entry(AttachmentStatus.DRAFT, Set.of(AttachmentStatus.PUBLISHED)),
                    Map.entry(AttachmentStatus.PUBLISHED,
                            Set.of(AttachmentStatus.ARCHIVED, AttachmentStatus.DELETED)),
                    Map.entry(AttachmentStatus.ARCHIVED,
                            Set.of(AttachmentStatus.PUBLISHED, AttachmentStatus.DELETED)),
                    Map.entry(AttachmentStatus.DELETED, Set.of(AttachmentStatus.RECOVERED)),
                    Map.entry(AttachmentStatus.RECOVERED,
                            Set.of(AttachmentStatus.PUBLISHED, AttachmentStatus.DELETED))
            );

    /**
     * Validates if the transition from the current status to the new status is allowed.
     *
     * @param attachment the attachment with the current status
     * @param status the new status
     * @return true if the transition is allowed, false otherwise
     */
    public boolean isValidTransition(final Attachment attachment,
            final AttachmentStatus status) {
        final Set<AttachmentStatus> allowedStatuses = TRANSITION_RULES.get(attachment.getStatus());
        return allowedStatuses != null && allowedStatuses.contains(status);
    }
}
