package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Booking of a desk, with the floor plan and the desk it belongs to.
 */
@Getter
@Setter
public class DeskBookingDTO extends BaseDTO {
    private UUID id;
    private UUID organizationId;
    /**
     * Name of the organization, so the booking can be shown without reading the organization,
     * e.g. in calendar feeds and reminders that run without a signed-in person.
     */
    private String organizationName;
    private UUID floorPlanId;
    private String floorPlanName;
    private String floorId;
    private UUID deskId;
    private String deskNumber;
    /**
     * What the booked desk is: a desk, a parking space or a meeting room.
     */
    private DeskType deskType = DeskType.DESK;
    private LocalDate date;
    private DeskBookingSlot slot;
    /**
     * Time range of a meeting room booking; {@code null} for other types.
     */
    private LocalTime startTime;
    private LocalTime endTime;
    /**
     * Title of a meeting room booking.
     */
    private String title;
    /**
     * Employees invited to a meeting room booking, ordered by name.
     */
    private List<BookingPersonDTO> attendees = List.of();
    /**
     * Whether the current person attends the meeting room booking instead of being booked for
     * it; only set in the own bookings.
     */
    private boolean attending;
    private BookingPersonDTO person;
    /**
     * The person who made the booking: the booker, or an admin booking on their behalf.
     */
    private BookingPersonDTO createdBy;
    /**
     * The series the booking is an occurrence of, if any.
     */
    private UUID seriesId;
    /**
     * Revision of the booking, incremented on every change; used as the sequence of calendar
     * events.
     */
    private int sequence;
}
