package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Rules for booking meeting rooms for a time range on a day, in addition to the rules of
 * {@link DeskBookingRules} that apply to every booking (date, booking window, weekdays,
 * closures, employment, active desk). A room cannot be booked twice for overlapping ranges, but
 * people may organize and attend overlapping meetings.
 */
public final class RoomBookingRules {
    public static final String ROOM_TIME_REQUIRED = "ROOM_TIME_REQUIRED";
    public static final String TIME_RANGE_NOT_SUPPORTED = "TIME_RANGE_NOT_SUPPORTED";
    public static final String DESK_BOOKING_SLOT_REQUIRED = "DESK_BOOKING_SLOT_REQUIRED";
    public static final String ROOM_TIME_INVALID = "ROOM_TIME_INVALID";
    public static final String ROOM_TIME_IN_PAST = "ROOM_TIME_IN_PAST";
    public static final String OUTSIDE_OPENING_HOURS = "OUTSIDE_OPENING_HOURS";
    public static final String ROOM_MAX_DURATION_EXCEEDED = "ROOM_MAX_DURATION_EXCEEDED";
    public static final String ROOM_ALREADY_BOOKED = "ROOM_ALREADY_BOOKED";
    public static final String ROOM_CAPACITY_EXCEEDED = "ROOM_CAPACITY_EXCEEDED";
    public static final String ROOM_TITLE_REQUIRED = "ROOM_TITLE_REQUIRED";
    public static final String ATTENDEE_NOT_EMPLOYED = "ATTENDEE_NOT_EMPLOYED";
    public static final String ROOM_SERIES_NOT_SUPPORTED = "ROOM_SERIES_NOT_SUPPORTED";
    public static final String OPENING_HOURS_INVALID = "OPENING_HOURS_INVALID";

    /**
     * Ranges start and end on quarter hours.
     */
    public static final int STEP_MINUTES = 15;
    private static final LocalTime NOON = LocalTime.NOON;

    private RoomBookingRules() {
    }

    /**
     * A time range of a day, the start inclusive and the end exclusive.
     */
    public record Range(LocalTime start, LocalTime end) {
        /**
         * Whether both ranges share a moment; ranges that only touch don't overlap.
         */
        public boolean overlaps(@NotNull final Range other) {
            return start.isBefore(other.end()) && other.start().isBefore(end);
        }

        public long minutes() {
            return Duration.between(start, end).toMinutes();
        }
    }

    /**
     * What a room booking is checked against.
     *
     * @param now
     *         the current time, so that today's ranges cannot start in the past
     * @param opensAt
     *         when the floor plan opens
     * @param closesAt
     *         when the floor plan closes
     * @param maxDurationMinutes
     *         how long a room can be booked at most
     * @param capacity
     *         seats of the room
     * @param roomBookings
     *         ranges the room is booked for on the date, without the booking itself
     * @param people
     *         the person the room is booked for and the attendees
     * @param attendeesNotEmployed
     *         attendees not employed by the organization on the date
     */
    public record Context(LocalDateTime now, LocalTime opensAt, LocalTime closesAt,
                          int maxDurationMinutes, Integer capacity,
                          Collection<Range> roomBookings, int people,
                          Collection<UUID> attendeesNotEmployed) {
    }

    /**
     * The slot a room booking takes: the morning if it ends by noon, the afternoon if it starts
     * at noon or later, otherwise the full day.
     */
    @NotNull
    public static DeskBookingSlot slotOf(@NotNull final Range range) {
        if (!range.end().isAfter(NOON)) {
            return DeskBookingSlot.MORNING;
        }
        if (!range.start().isBefore(NOON)) {
            return DeskBookingSlot.AFTERNOON;
        }
        return DeskBookingSlot.FULL_DAY;
    }

    /**
     * The rules a booking of the room for the range of the date violates; empty if the booking is
     * allowed.
     */
    @NotNull
    public static List<APIErrorDetailDTO> violations(@NotNull final LocalDate date,
            @NotNull final Range range, final String title, @NotNull final Context context) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        if (title == null || title.isBlank()) {
            errors.add(error(ROOM_TITLE_REQUIRED, "title", "A meeting room booking needs a title.",
                    null));
        }
        if (!range.start().isBefore(range.end()) || !onStep(range.start())
                || !onStep(range.end())) {
            errors.add(error(ROOM_TIME_INVALID, "startTime", MessageFormat.format(
                    "A meeting room is booked from a start to a later end in steps of {0} "
                            + "minutes.", STEP_MINUTES), range.start()));
            return errors;
        }
        if (date.equals(context.now().toLocalDate())
                && range.start().isBefore(context.now().toLocalTime())) {
            errors.add(error(ROOM_TIME_IN_PAST, "startTime",
                    "Meeting rooms cannot be booked for a time that has passed.", range.start()));
        }
        if (range.start().isBefore(context.opensAt())
                || range.end().isAfter(context.closesAt())) {
            errors.add(error(OUTSIDE_OPENING_HOURS, "startTime", MessageFormat.format(
                    "Meeting rooms of this floor plan can be booked from {0} to {1}.",
                    context.opensAt(), context.closesAt()), range.start()));
        }
        if (range.minutes() > context.maxDurationMinutes()) {
            errors.add(error(ROOM_MAX_DURATION_EXCEEDED, "endTime", MessageFormat.format(
                    "Meeting rooms can be booked for at most {0} minutes.",
                    context.maxDurationMinutes()), range.end()));
        }
        if (context.roomBookings().stream().anyMatch(range::overlaps)) {
            errors.add(error(ROOM_ALREADY_BOOKED, "startTime", MessageFormat.format(
                    "The meeting room is already booked on {0} at this time.", date),
                    range.start()));
        }
        if (context.capacity() != null && context.people() > context.capacity().intValue()) {
            errors.add(error(ROOM_CAPACITY_EXCEEDED, "attendeeIds", MessageFormat.format(
                    "The meeting room has {0} seats.", context.capacity()), context.people()));
        }
        for (final UUID attendee : context.attendeesNotEmployed()) {
            errors.add(error(ATTENDEE_NOT_EMPLOYED, "attendeeIds",
                    "The attendee is not employed by the organization on this date.", attendee));
        }
        return errors;
    }

    /**
     * Whether opening hours open before they close and lie on quarter hours.
     */
    public static boolean validOpeningHours(@NotNull final LocalTime opensAt,
            @NotNull final LocalTime closesAt) {
        return opensAt.isBefore(closesAt) && onStep(opensAt) && onStep(closesAt);
    }

    private static boolean onStep(final LocalTime time) {
        return time.getSecond() == 0 && time.getNano() == 0
                && time.getMinute() % STEP_MINUTES == 0;
    }

    private static APIErrorDetailDTO error(final String errorCode, final String source,
            final String detail, final Object value) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source(source)
                .detail(detail)
                .value(value)
                .build();
    }
}
