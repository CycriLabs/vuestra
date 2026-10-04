package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

/**
 * Tags of ledger entries: transactions, trades and valuations.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface EntryTagsCommandResource {
    @POST
    ProcessResponseDTO<Void> add(@PathParam("entryId") final UUID entryId,
            @NotNull @Valid final ProcessRequestDTO<AddTagDTO> payload);

    @POST
    @Path("{tagId}/delete")
    ProcessResponseDTO<Void> remove(@PathParam("entryId") final UUID entryId,
            @PathParam("tagId") final UUID tagId,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
