package com.cycrilabs.vuestra.notifications.core.channels.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationAttachmentDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;

/**
 * Notification handed to a {@link NotificationChannel} to send.
 *
 * @param id the id of the stored notification, e.g. to detect duplicates on the receiving side
 * @param organizationId the organization the event belongs to; {@code null} if none
 * @param attachments files to send along, for channels that support them
 */
public record NotificationMessage(UUID id, NotificationType type,
        NotificationRecipientDTO recipient, UUID organizationId, Map<String, String> params,
        List<NotificationAttachmentDTO> attachments) {
    public NotificationMessage(final UUID id, final NotificationType type,
            final NotificationRecipientDTO recipient, final UUID organizationId,
            final Map<String, String> params) {
        this(id, type, recipient, organizationId, params, List.of());
    }
}
