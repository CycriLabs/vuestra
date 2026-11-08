package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingChangeDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanAvailabilityDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SaveFloorPlanLayoutDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateFloorPlanDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Floor plans of organizations, their bookable desks and desk bookings. Desks are maintained
 * through the layout of a floor plan. Floor plans are visible to the members of their
 * organization and changed by its admins and owners; floor plans of archived organizations are
 * read-only.
 */
public interface FloorPlansService {
    /**
     * Creates a floor plan with an empty layout.
     */
    FloorPlanDTO createFloorPlan(CreateFloorPlanDTO floorPlan) throws DataNotFoundException;

    /**
     * Floor plans of the organization, without layout and desks.
     */
    ListDTO<FloorPlanDTO> readFloorPlans(UUID organizationId) throws DataNotFoundException;

    /**
     * The floor plan with layout and desks.
     */
    FloorPlanDTO readFloorPlan(UUID id) throws DataNotFoundException;

    FloorPlanDTO updateFloorPlan(UUID id, UpdateFloorPlanDTO floorPlan)
            throws DataNotFoundException;

    /**
     * Saves the layout and keeps the desks in sync with its desk markers: desks are created,
     * updated and deleted by marker ID.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         if the layout or its desks are invalid, or a deleted desk has upcoming bookings
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException
     *         if the version does not match the stored one
     */
    FloorPlanDTO saveLayout(UUID id, SaveFloorPlanLayoutDTO layout) throws DataNotFoundException;

    /**
     * Deletes the floor plan with its desks and their bookings.
     *
     * @return the removed bookings from today on, so that their persons can be notified
     */
    List<DeskBookingDTO> deleteFloorPlan(UUID id) throws DataNotFoundException;

    List<DeskDTO> readDesks(UUID floorPlanId) throws DataNotFoundException;

    /**
     * Closures of the floor plan, ordered by their start.
     */
    List<FloorPlanClosureDTO> readClosures(UUID floorPlanId) throws DataNotFoundException;

    /**
     * Closes the floor plan from one day until another; existing bookings on these days are kept.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         if the closure ends before it starts
     */
    FloorPlanClosureDTO createClosure(UUID floorPlanId, CreateFloorPlanClosureDTO closure)
            throws DataNotFoundException;

    void deleteClosure(UUID floorPlanId, UUID closureId) throws DataNotFoundException;

    /**
     * The desk booking settings of the organization, or the defaults if it has none.
     */
    DeskBookingSettingsDTO readDeskBookingSettings(UUID organizationId)
            throws DataNotFoundException;

    /**
     * Changes the desk booking settings of the organization; existing bookings are kept.
     */
    DeskBookingSettingsDTO updateDeskBookingSettings(UUID organizationId,
            UpdateDeskBookingSettingsDTO settings) throws DataNotFoundException;

    /**
     * The desks of the floor plan with their bookings on the given date, and the booking rules
     * that apply to the current person.
     *
     * @param personId
     *         the person whose team restrictions mark desks as restricted, e.g. an employee an
     *         admin books for; the current person if {@code null}. Other persons require the role
     *         admin or owner.
     * @param type
     *         the type of the desks to read, e.g. parking spaces; the capacity and the upcoming
     *         bookings are those of this type
     */
    FloorPlanAvailabilityDTO readAvailability(UUID floorPlanId, LocalDate date, UUID personId,
            DeskType type) throws DataNotFoundException;

    /**
     * Books a desk of the organization for the current person, or for the given employee if the
     * current person is an admin or owner; desks of other organizations are not found. Booking
     * for someone else is not limited by the booking window and the upcoming-booking limit.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         with the violated booking rules, e.g. {@code DESK_ALREADY_BOOKED}
     */
    DeskBookingDTO createBooking(UUID organizationId, CreateDeskBookingDTO booking)
            throws DataNotFoundException;

    /**
     * A booking of the current person, or of an organization the current person administrates;
     * other bookings are not found.
     */
    DeskBookingDTO readBooking(UUID id) throws DataNotFoundException;

    /**
     * Bookings of desks of the organization, filtered and paged by the request like
     * {@link #readMyBookings(DeskBookingsRequestDTO)}; for admins and owners only.
     */
    ListDTO<DeskBookingDTO> readOrganizationBookings(UUID organizationId,
            DeskBookingsRequestDTO request) throws DataNotFoundException;

    /**
     * Bookings of the current person across organizations, filtered and paged by the request.
     * Upcoming bookings and bookings without status are ordered by date and slot, completed ones
     * newest first.
     */
    ListDTO<DeskBookingDTO> readMyBookings(DeskBookingsRequestDTO request);

    /**
     * Moves an upcoming booking to another desk of the organization, date or slot. The change is
     * checked like a new booking, ignoring the booking itself. Own bookings can be changed until
     * the cancellation cutoff of their original date; admins and owners can change every booking
     * of their organization with the rules of booking for others. An occurrence of a series is
     * detached from its series.
     *
     * @return the booking before and after the change
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         with the violated booking rules, or {@code DESK_BOOKING_NOT_UPCOMING}
     */
    DeskBookingChangeDTO updateBooking(UUID id, UpdateDeskBookingDTO booking)
            throws DataNotFoundException;

    /**
     * Cancels a booking that is not in the past: an own booking until the cancellation cutoff,
     * or any booking of an organization the current person administrates.
     */
    void deleteBooking(UUID id) throws DataNotFoundException;
}
