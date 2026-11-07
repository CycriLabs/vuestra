package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.boundary;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.CalendarFeedQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control.DeskBookingCalendars;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.CalendarFeedsService;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.DeskBookingSystemService;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class CalendarFeedQueryServiceImpl implements CalendarFeedQueryService {
    private final CalendarFeedsService calendarFeedsService;
    private final DeskBookingSystemService deskBookingSystemService;
    private final DeskBookingCalendars calendars;

    @Override
    public CalendarFeedDTO readMine() {
        return calendarFeedsService.readCalendarFeed();
    }

    @Override
    public String readFeed(final String token) throws DataNotFoundException {
        final List<DeskBookingDTO> bookings = deskBookingSystemService.readFeedBookings(token);
        final Map<UUID, String> organizations = bookings.stream()
                .collect(Collectors.toMap(DeskBookingDTO::getOrganizationId,
                        DeskBookingDTO::getOrganizationName, (first, second) -> first));
        return calendars.feed(bookings, organizations);
    }
}
