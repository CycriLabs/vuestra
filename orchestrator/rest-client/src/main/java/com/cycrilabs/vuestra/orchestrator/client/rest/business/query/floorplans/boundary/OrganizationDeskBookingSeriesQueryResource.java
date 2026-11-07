package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.entity.DeskBookingSeriesPreviewParamDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingOccurrenceDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface OrganizationDeskBookingSeriesQueryResource {
    /**
     * Preview a series before booking it: every date of the recurrence with the booking rules it
     * violates, like a booking of that date. Nothing is booked. An invalid series is rejected
     * with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param organizationId The organization ID
     * @param params Desk, slot and recurrence
     * @return The dates of the series with their violations
     */
    @GET
    @Path("preview")
    List<DeskBookingOccurrenceDTO> preview(@PathParam("id") final UUID organizationId,
            @BeanParam @Valid final DeskBookingSeriesPreviewParamDTO params);
}
