package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

/**
 * A recurring booking of a desk for the same slot, see {@link DeskBookingRecurrence}.
 */
@Getter
@Setter
public class CreateDeskBookingSeriesDTO {
    public static final int MAX_INTERVAL = 52;

    @NotNull
    private UUID deskId;
    @NotNull
    private DeskBookingSlot slot;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    private DeskBookingFrequency frequency;
    /**
     * Every how many days or weeks the series repeats.
     */
    @Min(1)
    @Max(MAX_INTERVAL)
    private int interval = 1;
    /**
     * The weekdays of a weekly series.
     */
    private Set<DayOfWeek> weekdays;
    /**
     * The employee to book the desks for; {@code null} books them for the current person. Only
     * admins and owners of the organization may book for others.
     */
    private UUID personId;

    public DeskBookingRecurrence recurrence() {
        return new DeskBookingRecurrence(startDate, endDate, frequency, interval, weekdays);
    }
}
