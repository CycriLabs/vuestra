package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

/**
 * Booking of a desk for the current person: desks and parking spaces for a slot, meeting rooms
 * for a time range with a title and attendees.
 */
@Getter
@Setter
public class CreateDeskBookingDTO {
    public static final int TITLE_MAX_LENGTH = 200;

    @NotNull
    private UUID deskId;
    @NotNull
    private LocalDate date;
    /**
     * Required for desks and parking spaces; derived from the time range for meeting rooms.
     */
    private DeskBookingSlot slot;
    /**
     * Start of a meeting room booking, in 15-minute steps; required for meeting rooms, not
     * allowed for other types.
     */
    private LocalTime startTime;
    /**
     * End of a meeting room booking, after the start; required for meeting rooms.
     */
    private LocalTime endTime;
    /**
     * Title of a meeting room booking.
     */
    @Size(max = TITLE_MAX_LENGTH)
    private String title;
    /**
     * Employees invited to a meeting room booking, besides the person it is booked for.
     */
    private Set<UUID> attendeeIds = Set.of();
    /**
     * The employee to book the desk for; {@code null} books it for the current person. Only
     * admins and owners of the organization may book for others.
     */
    private UUID personId;
}
