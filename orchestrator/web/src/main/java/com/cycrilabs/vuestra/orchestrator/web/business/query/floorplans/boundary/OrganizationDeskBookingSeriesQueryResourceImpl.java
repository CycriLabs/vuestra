package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.DeskBookingsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.OrganizationDeskBookingSeriesQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.entity.DeskBookingSeriesPreviewParamDTO;
import com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary.FloorPlanErrors;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingOccurrenceDTO;

@RequiredArgsConstructor
@RequestScoped
public class OrganizationDeskBookingSeriesQueryResourceImpl
        implements OrganizationDeskBookingSeriesQueryResource {
    private final DeskBookingsQueryService service;

    @Override
    public List<DeskBookingOccurrenceDTO> preview(final UUID organizationId,
            final DeskBookingSeriesPreviewParamDTO params) {
        return FloorPlanErrors.answer(() -> service.previewSeries(organizationId,
                params.toSeries()));
    }
}
