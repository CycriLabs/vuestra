package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

/**
 * Commands on the security watchlist. Invalid requests are answered with 400 and the code
 * {@code VALIDATION_ERROR}, unknown groups and unwatched securities in the path with 404.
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

    /**
     * Replaces the groups of the watched security; an empty list leaves it ungrouped. Rejected
     * if a group does not exist.
     */
    @PUT
    @Path("{securityId}/groups")
    ProcessResponseDTO<WatchlistEntryDTO> updateEntryGroups(
            @PathParam("securityId") final UUID securityId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWatchlistEntryGroupsDTO> payload);

    /**
     * Replaces the note of the watched security and responds with its entry; {@code null} or a
     * blank note clears it. Notes are trimmed and limited to 2,000 characters.
     */
    @PUT
    @Path("{securityId}/notes")
    ProcessResponseDTO<WatchlistEntryDTO> updateEntryNotes(
            @PathParam("securityId") final UUID securityId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWatchlistEntryNotesDTO> payload);

    /**
     * Creates the group after all existing groups; a name that another group has regardless of
     * case is answered with 409.
     */
    @POST
    @Path("groups")
    ProcessResponseDTO<WatchlistGroupDTO> createGroup(
            @NotNull @Valid final ProcessRequestDTO<CreateWatchlistGroupDTO> payload);

    /**
     * Renames the group; a name that another group has regardless of case is answered with 409.
     */
    @PUT
    @Path("groups/{groupId}")
    ProcessResponseDTO<WatchlistGroupDTO> updateGroup(@PathParam("groupId") final UUID groupId,
            @NotNull @Valid final ProcessRequestDTO<UpdateWatchlistGroupDTO> payload);

    /**
     * Deletes the group; its securities stay on the watchlist and keep their other groups.
     */
    @DELETE
    @Path("groups/{groupId}")
    ProcessResponseDTO<Void> deleteGroup(@PathParam("groupId") final UUID groupId);

    /**
     * Orders the groups as given and responds with all groups in their new order; the ids must
     * be exactly the ids of the existing groups.
     */
    @PUT
    @Path("groups/order")
    ProcessResponseDTO<List<WatchlistGroupDTO>> reorderGroups(
            @NotNull @Valid final ProcessRequestDTO<ReorderWatchlistGroupsDTO> payload);
}
