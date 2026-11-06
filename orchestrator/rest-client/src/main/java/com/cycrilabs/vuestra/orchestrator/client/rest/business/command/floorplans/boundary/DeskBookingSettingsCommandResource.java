package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;

/**
 * Desk booking settings of an organization; changing them requires the role admin or owner
 * (HTTP 403 otherwise). Other organizations are reported as HTTP 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface DeskBookingSettingsCommandResource {
    /**
     * Change the desk booking settings of the organization; existing bookings are kept.
     *
     * @param organizationId The organization ID
     * @param request Booking window, upcoming-booking limit and cancellation cutoff
     * @return The changed settings
     */
    @PUT
    ProcessResponseDTO<DeskBookingSettingsDTO> update(@PathParam("id") final UUID organizationId,
            @NotNull @Valid final ProcessRequestDTO<UpdateDeskBookingSettingsDTO> request);
}
