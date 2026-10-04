package com.cycrilabs.vuestra.accounting.client.rest.tags.boundary;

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

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Tags of ledger entries: transactions, trades and valuations.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface EntryTagsResource {
    @GET
    ListDTO<TagDTO> read(@PathParam("entryId") final UUID entryId);

    @POST
    Response add(@PathParam("entryId") final UUID entryId,
            @NotNull @Valid final AddTagDTO payload);

    @DELETE
    @Path("{tagId}")
    Response remove(@PathParam("entryId") final UUID entryId,
            @PathParam("tagId") final UUID tagId);
}
