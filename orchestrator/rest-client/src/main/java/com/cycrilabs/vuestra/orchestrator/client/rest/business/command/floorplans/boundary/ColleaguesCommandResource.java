package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.floorplans.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ColleaguesCommandResource {
    /**
     * Mark a colleague as favourite of the current person; adding a favourite again keeps it.
     * The colleague has to be employed in an organization of the current person; otherwise, and
     * for the current person itself ({@code COLLEAGUE_SELF}), HTTP 400 {@code VALIDATION_ERROR}.
     */
    @PUT
    @Path("{colleagueId}")
    ProcessResponseDTO<FavouriteColleagueDTO> add(@PathParam("colleagueId") final UUID colleagueId);

    /**
     * Remove a colleague from the favourites of the current person, if present.
     */
    @DELETE
    @Path("{colleagueId}")
    void remove(@PathParam("colleagueId") final UUID colleagueId);
}
