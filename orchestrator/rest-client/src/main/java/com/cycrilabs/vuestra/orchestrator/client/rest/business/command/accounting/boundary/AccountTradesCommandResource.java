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

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountTradesCommandResource {
    /**
     * Buys or sells a security in an investment or crypto account.
     */
    @POST
    ProcessResponseDTO<TradeDTO> create(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<CreateTradeDTO> payload);

    @POST
    @Path("{id}/delete")
    ProcessResponseDTO<Void> delete(@PathParam("accountId") final UUID accountId,
            @PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
