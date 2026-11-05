package com.cycrilabs.vuestra.notifications.core.channels.control;

import java.util.Map;
import java.util.UUID;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;

/**
 * Notification handed to a {@link NotificationChannel} to send.
 *
 * @param id the id of the stored notification, e.g. to detect duplicates on the receiving side
 * @param organizationId the organization the event belongs to; {@code null} if none
 */
public record NotificationMessage(UUID id, NotificationType type,
        NotificationRecipientDTO recipient, UUID organizationId, Map<String, String> params) {
}
