package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * A recurring booking of a desk. Its occurrences are regular desk bookings that reference the
 * series; dates of the recurrence without an occurrence were skipped or cancelled.
 */
@Getter
@Setter
public class DeskBookingSeriesDTO extends BaseDTO {
    private UUID id;
    private UUID organizationId;
    private UUID floorPlanId;
    private String floorPlanName;
    private UUID deskId;
    private String deskNumber;
    private DeskType deskType = DeskType.DESK;
    private DeskBookingSlot slot;
    private LocalDate startDate;
    private LocalDate endDate;
    private DeskBookingFrequency frequency;
    private int interval;
    private Set<DayOfWeek> weekdays;
    private BookingPersonDTO person;
    private BookingPersonDTO createdBy;
    /**
     * Revision of the series, incremented on every change of its occurrences; used as the
     * sequence of calendar events.
     */
    private int sequence;
    /**
     * The occurrences of the series, ordered by date.
     */
    private List<DeskBookingDTO> occurrences;
    /**
     * The dates that could not be booked when the series was created, with the reason; only
     * set in the result of creating a series.
     */
    private List<DeskBookingOccurrenceDTO> skipped;

    public DeskBookingRecurrence recurrence() {
        return new DeskBookingRecurrence(startDate, endDate, frequency, interval, weekdays);
    }
}
