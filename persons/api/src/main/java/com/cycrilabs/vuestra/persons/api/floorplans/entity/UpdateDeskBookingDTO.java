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
 * The new desk, date and slot of a booking, or the new room, date, time range, title and
 * attendees of a meeting room booking; the person stays the same.
 */
@Getter
@Setter
public class UpdateDeskBookingDTO {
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
    @Size(max = CreateDeskBookingDTO.TITLE_MAX_LENGTH)
    private String title;
    /**
     * Employees invited to a meeting room booking, besides the person it is booked for.
     */
    private Set<UUID> attendeeIds = Set.of();
}
