package com.cycrilabs.vuestra.accounting.client.rest.watchlist.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.AddWatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistDTO;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WatchlistResource {
    /**
     * Lists the watched securities ordered by ticker.
     */
    @GET
    WatchlistDTO read();

    /**
     * Adds the security to the watchlist and responds with the {@link WatchlistEntryDTO} (201); a
     * security that is already watched is not added again, its existing entry is returned.
     */
    @POST
    Response add(@NotNull @Valid final AddWatchlistEntryDTO payload);

    @DELETE
    @Path("{securityId}")
    Response remove(@PathParam("securityId") final UUID securityId);
}
