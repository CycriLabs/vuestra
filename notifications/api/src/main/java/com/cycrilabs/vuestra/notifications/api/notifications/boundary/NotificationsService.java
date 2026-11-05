package com.cycrilabs.vuestra.notifications.api.notifications.boundary;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.CreateNotificationDTO;

/**
 * Notifies persons about events through the available channels, e.g. email.
 */
public interface NotificationsService {
    /**
     * Stores the notification for each available channel that can reach the recipient; the
     * notifications are sent asynchronously after the current transaction commits, so a rolled
     * back business change does not notify anyone.
     */
    void enqueue(CreateNotificationDTO notification);
}
