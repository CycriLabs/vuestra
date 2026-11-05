package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.notifications.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.notifications.api.preferences.entity.UpdateNotificationPreferencesDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface NotificationPreferencesCommandResource {
    /**
     * Update notification preferences of the current person; preferences that are not listed
     * stay as they are. An unavailable channel or a type and channel listed twice are rejected
     * with HTTP 400 {@code VALIDATION_ERROR}.
     *
     * @param request The preferences to change
     */
    @PUT
    @Path("mine")
    ProcessResponseDTO<Void> updateMine(
            @NotNull @Valid final ProcessRequestDTO<UpdateNotificationPreferencesDTO> request);
}
