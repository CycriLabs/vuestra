package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.Getter;
import lombok.Setter;

/**
 * Desk booking settings of an organization, see {@link DeskBookingSettingsDTO}.
 */
@Getter
@Setter
public class UpdateDeskBookingSettingsDTO {
    public static final int MAX_DAYS = 365;
    public static final int MAX_UPCOMING_BOOKINGS = 999;
    public static final int MIN_ROOM_DURATION_MINUTES = 15;
    public static final int MAX_ROOM_DURATION_MINUTES = 1440;

    @Min(0)
    @Max(MAX_DAYS)
    private int windowDays;
    @Min(0)
    @Max(MAX_UPCOMING_BOOKINGS)
    private int maxUpcomingBookings;
    @Min(0)
    @Max(MAX_DAYS)
    private int cancellationCutoffDays;
    /**
     * {@code null} keeps the current value.
     */
    @Min(0)
    @Max(MAX_UPCOMING_BOOKINGS)
    private Integer maxUpcomingParkingBookings;
    /**
     * {@code null} keeps the current value.
     */
    @Min(MIN_ROOM_DURATION_MINUTES)
    @Max(MAX_ROOM_DURATION_MINUTES)
    private Integer roomMaxDurationMinutes;
    /**
     * {@code null} keeps the current value.
     */
    private Boolean recurringBookingsEnabled;
    /**
     * {@code null} keeps the current value.
     */
    @Min(1)
    @Max(MAX_DAYS)
    private Integer seriesHorizonDays;
    /**
     * {@code null} keeps the current value.
     */
    private Boolean bookerNamesVisible;
    /**
     * {@code null} keeps the current value.
     */
    private Boolean presenceReportEnabled;
}
