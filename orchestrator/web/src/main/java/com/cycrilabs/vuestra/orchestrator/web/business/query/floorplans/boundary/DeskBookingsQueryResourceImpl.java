package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.DeskBookingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingsQueryResourceImpl implements DeskBookingsQueryResource {
    private final DeskBookingsQueryService service;

    @Override
    public ListDTO<DeskBookingDTO> readMine(final DeskBookingsRequestParamDTO requestParams) {
        return service.readMine(
                DeskBookingsRequestParamMapper.toDeskBookingsRequest(requestParams));
    }

    @Override
    public Response readCalendar(final UUID bookingId) {
        return CalendarResponses.attachment(
                FloorPlanErrors.answer(() -> service.readBookingCalendar(bookingId)),
                "desk-booking.ics");
    }
}
