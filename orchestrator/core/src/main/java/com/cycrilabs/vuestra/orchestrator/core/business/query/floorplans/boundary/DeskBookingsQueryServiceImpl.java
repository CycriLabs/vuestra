package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.boundary;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.DeskBookingCalendars;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.DeskBookingsCsv;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSeriesService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingOccurrenceDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingsRequestDTO;
import com.cycrilabs.vuestra.persons.api.organizations.boundary.OrganizationsService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsQueryServiceImpl implements DeskBookingsQueryService {
    /**
     * Bookings read per page when exporting.
     */
    static final int EXPORT_PAGE_SIZE = 500;

    private final FloorPlansService service;
    private final DeskBookingSeriesService seriesService;
    private final OrganizationsService organizationsService;
    private final DeskBookingCalendars calendars;

    @Override
    public ListDTO<DeskBookingDTO> readMine(final DeskBookingsRequestDTO request) {
        return service.readMyBookings(request);
    }

    @Override
    public ListDTO<DeskBookingDTO> readOrganization(final UUID organizationId,
            final DeskBookingsRequestDTO request) throws DataNotFoundException {
        return service.readOrganizationBookings(organizationId, request);
    }

    @Override
    public String exportOrganization(final UUID organizationId,
            final DeskBookingsRequestDTO request) throws DataNotFoundException {
        final List<DeskBookingDTO> bookings = new ArrayList<>();
        request.setTop(Integer.valueOf(EXPORT_PAGE_SIZE));
        request.setSkip(Integer.valueOf(0));
        while (true) {
            final ListDTO<DeskBookingDTO> page =
                    service.readOrganizationBookings(organizationId, request);
            bookings.addAll(page.getData());
            if (page.getData().size() < EXPORT_PAGE_SIZE) {
                break;
            }
            request.setSkip(Integer.valueOf(bookings.size()));
        }
        return DeskBookingsCsv.write(bookings,
                service.readFloorPlans(organizationId).getData());
    }

    @Override
    public List<DeskBookingOccurrenceDTO> previewSeries(final UUID organizationId,
            final CreateDeskBookingSeriesDTO series) throws DataNotFoundException {
        return seriesService.previewSeries(organizationId, series);
    }

    @Override
    public DeskBookingSeriesDTO readSeries(final UUID seriesId) throws DataNotFoundException {
        return seriesService.readSeries(seriesId);
    }

    @Override
    public String readBookingCalendar(final UUID bookingId) throws DataNotFoundException {
        final DeskBookingDTO booking = service.readBooking(bookingId);
        return calendars.booking(booking,
                organizationsService.read(booking.getOrganizationId()).getName());
    }

    @Override
    public String readSeriesCalendar(final UUID seriesId) throws DataNotFoundException {
        final DeskBookingSeriesDTO series = seriesService.readSeries(seriesId);
        return calendars.series(series,
                organizationsService.read(series.getOrganizationId()).getName());
    }
}
