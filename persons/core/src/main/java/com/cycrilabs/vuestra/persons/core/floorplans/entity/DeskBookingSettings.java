package com.cycrilabs.vuestra.persons.core.floorplans.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Desk booking settings of an organization. Organizations without settings use the defaults of
 * a new instance; the booking window then comes from the configuration.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_desk_booking_settings_organization",
        columnNames = DeskBookingSettings.COLUMN_ORGANIZATION_ID))
public class DeskBookingSettings extends BaseEntity {
    public static final String COLUMN_ORGANIZATION_ID = "organization_id";
    public static final int DEFAULT_ROOM_MAX_DURATION_MINUTES = 240;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ORGANIZATION_ID,
            foreignKey = @ForeignKey(name = "fk_desk_booking_settings_organization"))
    private Person organization;
    /**
     * How many days ahead of today desks can be booked.
     */
    private int windowDays;
    /**
     * How many desk bookings from today on a person may have in the organization; 0 is
     * unlimited.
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
    private int roomMaxDurationMinutes = DEFAULT_ROOM_MAX_DURATION_MINUTES;
    /**
     * How many days before the booking date own bookings can be cancelled at the latest; 0
     * allows cancelling on the day itself.
     */
    private int cancellationCutoffDays;
    /**
     * Whether desks can be booked as a recurring series.
     */
    private boolean recurringBookingsEnabled = true;
    /**
     * How many days ahead of today a series may reach; replaces the booking window for series.
     */
    private int seriesHorizonDays;
    /**
     * Whether employees see who booked a desk; admins and owners always do.
     */
    private boolean bookerNamesVisible = true;
    /**
     * Whether admins and owners can open the presence report, which contains personal data.
     */
    private boolean presenceReportEnabled = true;
}
