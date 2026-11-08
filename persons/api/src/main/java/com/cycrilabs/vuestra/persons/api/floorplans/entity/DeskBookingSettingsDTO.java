package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * Desk booking settings of an organization.
 */
@Getter
@Setter
public class DeskBookingSettingsDTO {
    private UUID organizationId;
    /**
     * How many days ahead of today desks can be booked.
     */
    private int windowDays;
    /**
     * How many bookings from today on a person may have in the organization; 0 is unlimited.
     */
    private int maxUpcomingBookings;
    /**
     * How many parking bookings from today on a person may have in the organization; 0 is
     * unlimited. {@link #maxUpcomingBookings} only counts desk bookings.
     */
    private int maxUpcomingParkingBookings;
    /**
     * How long a meeting room can be booked at most.
     */
    private int roomMaxDurationMinutes;
    /**
     * How many days before the booking date own bookings can be cancelled at the latest; 0
     * allows cancelling on the day itself.
     */
    private int cancellationCutoffDays;
    /**
     * Whether desks can be booked as a recurring series.
     */
    private boolean recurringBookingsEnabled;
    /**
     * How many days ahead of today a series may reach; replaces the booking window for series.
     */
    private int seriesHorizonDays;
    /**
     * Whether employees see who booked a desk; admins and owners always do.
     */
    private boolean bookerNamesVisible;
    /**
     * Whether admins and owners can open the presence report.
     */
    private boolean presenceReportEnabled;
}
