package com.cycrilabs.vuestra.persons.client.rest.floorplans.entity;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingStatus;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;

/**
 * Query parameters of the own desk bookings. Without {@code status}, {@code from} and
 * {@code to}, the bookings of today and later are returned.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class DeskBookingsRequestParamDTO extends ListRequestParamDTO {
    /**
     * Only bookings on or after this date.
     */
    @QueryParam("from")
    private LocalDate from;
    /**
     * Only bookings on or before this date.
     */
    @QueryParam("to")
    private LocalDate to;
    /**
     * Only upcoming ({@code bookingDate >= today}, oldest first) or completed
     * ({@code bookingDate < today}, newest first) bookings.
     */
    @QueryParam("status")
    private DeskBookingStatus status;
    /**
     * Only bookings of desks of these organizations.
     */
    @QueryParam("organization")
    private Set<UUID> organizations;
    /**
     * Only bookings of desks of these floor plans.
     */
    @QueryParam("floorPlan")
    private Set<UUID> floorPlans;
    /**
     * Only bookings of these desks.
     */
    @QueryParam("desk")
    private Set<UUID> desks;
    /**
     * Only bookings of these persons.
     */
    @QueryParam("person")
    private Set<UUID> persons;
    /**
     * Only bookings for these slots.
     */
    @QueryParam("slot")
    private Set<DeskBookingSlot> slots;
    /**
     * Only bookings of desks of these types.
     */
    @QueryParam("type")
    private Set<DeskType> types;
    /**
     * Case-insensitive search in the desk number and the floor plan name, and in the name of the
     * booking person when listing the bookings of an organization.
     */
    @QueryParam("search")
    private String search;
}
