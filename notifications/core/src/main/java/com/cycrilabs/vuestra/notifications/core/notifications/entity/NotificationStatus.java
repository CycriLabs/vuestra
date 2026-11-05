package com.cycrilabs.vuestra.notifications.core.notifications.entity;

public enum NotificationStatus {
    /**
     * Waiting to be sent, either for the first time or again after a failed attempt.
     */
    PENDING,
    SENT,
    /**
     * Gave up after the maximum number of attempts.
     */
    FAILED
}
