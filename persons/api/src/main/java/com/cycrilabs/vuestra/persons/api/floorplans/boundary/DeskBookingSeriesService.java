package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingOccurrenceDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Recurring desk bookings. Every occurrence is checked with the rules of a single booking, see
 * {@link FloorPlansService#createBooking}, except that the series horizon of the organization
 * replaces the booking window. Earlier occurrences of the series count against the
 * upcoming-booking limit.
 */
public interface DeskBookingSeriesService {
    /**
     * Every date of the series with the booking rules it violates; nothing is booked.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         if the series itself is invalid, e.g. {@code SERIES_END_BEFORE_START}
     */
    List<DeskBookingOccurrenceDTO> previewSeries(UUID organizationId,
            CreateDeskBookingSeriesDTO series) throws DataNotFoundException;

    /**
     * Books the dates of the series that violate no rule; the others are returned as skipped.
     *
     * @throws com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException
     *         if the series is invalid or no date can be booked
     *         ({@code SERIES_HAS_NO_VALID_OCCURRENCE})
     */
    DeskBookingSeriesDTO createSeries(UUID organizationId, CreateDeskBookingSeriesDTO series)
            throws DataNotFoundException;

    /**
     * A series of the current person, or of an organization the current person administrates,
     * with its occurrences; other series are not found.
     */
    DeskBookingSeriesDTO readSeries(UUID id) throws DataNotFoundException;

    /**
     * Cancels the upcoming occurrences of the series that can still be cancelled: own ones until
     * the cancellation cutoff, all of them for admins and owners. The series and its past
     * occurrences are kept.
     *
     * @return the cancelled occurrences, so that their person can be notified
     */
    List<DeskBookingDTO> deleteSeries(UUID id) throws DataNotFoundException;
}
