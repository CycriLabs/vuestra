package com.cycrilabs.vuestra.notifications.api.notifications.entity;

/**
 * Event a notification informs about. Each type has its own templates per channel.
 */
public enum NotificationType {
    DESK_BOOKING_CREATED,
    DESK_BOOKING_CANCELLED,
    /**
     * Someone else, e.g. an admin, booked a desk for the recipient.
     */
    DESK_BOOKING_CREATED_BY_OTHER,
    /**
     * Someone else, e.g. an admin, cancelled a booking of the recipient.
     */
    DESK_BOOKING_CANCELLED_BY_OTHER,
    /**
     * An upcoming booking of the recipient was removed because its floor plan was deleted.
     */
    DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN
}
