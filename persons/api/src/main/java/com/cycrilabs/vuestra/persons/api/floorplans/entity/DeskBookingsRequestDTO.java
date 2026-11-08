package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

/**
 * Filter and paging of the own desk bookings. Without {@link #status}, {@link #from} and
 * {@link #to}, the bookings of today and later are returned.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class DeskBookingsRequestDTO extends PageRequestDTO {
    /**
     * Only bookings on or after this date.
     */
    private LocalDate from;
    /**
     * Only bookings on or before this date.
     */
    private LocalDate to;
    /**
     * Only upcoming or completed bookings; also decides the order. If {@code null}, bookings are
     * ordered oldest first.
     */
    private DeskBookingStatus status;
    /**
     * Only bookings of desks of these organizations.
     */
    private Set<UUID> organizations;
    /**
     * Only bookings of desks of these floor plans.
     */
    private Set<UUID> floorPlans;
    /**
     * Only bookings of these desks.
     */
    private Set<UUID> desks;
    /**
     * Only bookings of these persons.
     */
    private Set<UUID> persons;
    /**
     * Only bookings for these slots.
     */
    private Set<DeskBookingSlot> slots;
    /**
     * Only bookings of desks of these types.
     */
    private Set<DeskType> types;
    /**
     * Case-insensitive search in the desk number and the floor plan name, and in the name of the
     * booking person when listing the bookings of an organization.
     */
    private String search;
}
