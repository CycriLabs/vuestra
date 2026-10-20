package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

/**
 * Commands on the security watchlist. Invalid requests are answered with 400 and the code
 * {@code VALIDATION_ERROR}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WatchlistCommandResource {
    /**
     * Adds the security to the watchlist; a security that is already watched is not added again,
     * its existing entry is returned. Rejected if the security does not exist.
     */
    @POST
    ProcessResponseDTO<WatchlistEntryDTO> add(
            @NotNull @Valid final ProcessRequestDTO<AddWatchlistEntryDTO> payload);

    /**
     * Removes the security from the watchlist. Rejected if the security is not watched.
     */
    @DELETE
    @Path("{securityId}")
    ProcessResponseDTO<Void> remove(@PathParam("securityId") final UUID securityId);
}
