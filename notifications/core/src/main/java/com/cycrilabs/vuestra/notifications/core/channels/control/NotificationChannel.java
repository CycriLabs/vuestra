package com.cycrilabs.vuestra.notifications.core.channels.control;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;

/**
 * Way to send notifications, e.g. email. Implementations are CDI beans and are identified by their
 * {@link #id()}, which is stored with each notification. Every available channel that can reach
 * the recipient gets its own notification.
 */
public interface NotificationChannel {
    String id();

    /**
     * Whether the channel is configured to be used, e.g. has a server to send to; an unavailable
     * channel neither gets new notifications nor sends pending ones.
     */
    default boolean isAvailable() {
        return true;
    }

    /**
     * Whether the channel can reach the recipient, e.g. whether the recipient has an email.
     */
    default boolean canReach(final NotificationRecipientDTO recipient) {
        return true;
    }

    /**
     * Sends the notification.
     *
     * @throws NotificationDeliveryException if the notification could not be sent; it is sent
     *         again later
     */
    void send(NotificationMessage message);
}
