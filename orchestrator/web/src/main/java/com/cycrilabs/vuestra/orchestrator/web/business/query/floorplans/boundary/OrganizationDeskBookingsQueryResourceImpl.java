package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OrganizationDeskBookingsQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamDTO;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.entity.DeskBookingsRequestParamMapper;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationDeskBookingsQueryResourceImpl
        implements OrganizationDeskBookingsQueryResource {
    private static final String CSV_MEDIA_TYPE = "text/csv; charset=UTF-8";
    private static final String FILE_NAME = "desk-bookings.csv";

    private final DeskBookingsQueryService service;

    @Override
    public ListDTO<DeskBookingDTO> read(final UUID organizationId,
            final DeskBookingsRequestParamDTO requestParams) {
        return FloorPlanErrors.answer(() -> service.readOrganization(organizationId,
                DeskBookingsRequestParamMapper.toDeskBookingsRequest(requestParams)));
    }

    @Override
    public Response export(final UUID organizationId,
            final DeskBookingsRequestParamDTO requestParams) {
        final String csv = FloorPlanErrors.answer(() -> service.exportOrganization(
                organizationId,
                DeskBookingsRequestParamMapper.toDeskBookingsRequest(requestParams)));
        return Response.ok(csv, CSV_MEDIA_TYPE)
                .header("Content-Disposition", "attachment; filename=\"" + FILE_NAME + "\"")
                .build();
    }
}
