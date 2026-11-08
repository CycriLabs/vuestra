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
    DESK_BOOKING_REMOVED_WITH_FLOOR_PLAN,
    /**
     * The recipient moved a booking to another desk, date or slot.
     */
    DESK_BOOKING_CHANGED,
    /**
     * Someone else, e.g. an admin, changed a booking of the recipient.
     */
    DESK_BOOKING_CHANGED_BY_OTHER,
    /**
     * The recipient booked a desk as a recurring series.
     */
    DESK_BOOKING_SERIES_CREATED,
    /**
     * Someone else, e.g. an admin, booked a desk for the recipient as a recurring series.
     */
    DESK_BOOKING_SERIES_CREATED_BY_OTHER,
    /**
     * The recipient cancelled the upcoming occurrences of a series.
     */
    DESK_BOOKING_SERIES_CANCELLED,
    /**
     * Someone else, e.g. an admin, cancelled the upcoming occurrences of a series of the
     * recipient.
     */
    DESK_BOOKING_SERIES_CANCELLED_BY_OTHER,
    /**
     * The recipient has booked a desk for the next day.
     */
    DESK_BOOKING_REMINDER,
    /**
     * Someone booked a meeting room and invited the recipient as an attendee.
     */
    ROOM_BOOKING_INVITATION,
    /**
     * A room booking the recipient attends was moved, or the recipient was kept as an attendee
     * of a changed booking.
     */
    ROOM_BOOKING_INVITATION_CHANGED,
    /**
     * A room booking the recipient attended was cancelled, or the recipient was removed from its
     * attendees.
     */
    ROOM_BOOKING_INVITATION_CANCELLED
}
