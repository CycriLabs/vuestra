package com.cycrilabs.vuestra.accounting.client.rest.watchlist.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.CreateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.ReorderWatchlistGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryGroupsDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistEntryNotesDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.UpdateWatchlistGroupDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistGroupDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WatchlistResource {
    /**
     * Lists the watched securities ordered by ticker, together with all groups in their order.
     */
    @GET
    WatchlistDTO read();

    /**
     * Adds the security to the watchlist with the given groups and note and responds with the
     * {@link WatchlistEntryDTO} (201); a security that is already watched is not added again, its
     * existing entry is returned unchanged. An unknown security or group is answered with 404.
     */
    @POST
    Response add(@NotNull @Valid final AddWatchlistEntryDTO payload);

    @DELETE
    @Path("{securityId}")
    Response remove(@PathParam("securityId") final UUID securityId);

    /**
     * Replaces the groups of the watched security and responds with its
     * {@link WatchlistEntryDTO}; an unwatched security or unknown groups are answered with 404.
     */
    @PUT
    @Path("{securityId}/groups")
    WatchlistEntryDTO updateEntryGroups(@PathParam("securityId") final UUID securityId,
            @NotNull @Valid final UpdateWatchlistEntryGroupsDTO payload);

    /**
     * Replaces the note of the watched security and responds with its {@link WatchlistEntryDTO};
     * {@code null} or a blank note clears it, and an unwatched security is answered with 404.
     */
    @PUT
    @Path("{securityId}/notes")
    WatchlistEntryDTO updateEntryNotes(@PathParam("securityId") final UUID securityId,
            @NotNull @Valid final UpdateWatchlistEntryNotesDTO payload);

    /**
     * Creates the group after all existing groups and responds with the
     * {@link WatchlistGroupDTO} (201); a name that another group has regardless of case is
     * answered with 409.
     */
    @POST
    @Path("groups")
    Response createGroup(@NotNull @Valid final CreateWatchlistGroupDTO payload);

    /**
     * Renames the group; a name that another group has regardless of case is answered with 409.
     */
    @PUT
    @Path("groups/{groupId}")
    WatchlistGroupDTO updateGroup(@PathParam("groupId") final UUID groupId,
            @NotNull @Valid final UpdateWatchlistGroupDTO payload);

    /**
     * Deletes the group (204); its securities stay on the watchlist.
     */
    @DELETE
    @Path("groups/{groupId}")
    Response deleteGroup(@PathParam("groupId") final UUID groupId);

    /**
     * Orders the groups as given and responds with all groups in their new order; the ids must
     * be exactly the ids of the existing groups (400 otherwise).
     */
    @PUT
    @Path("groups/order")
    List<WatchlistGroupDTO> reorderGroups(@NotNull @Valid final ReorderWatchlistGroupsDTO payload);
}
