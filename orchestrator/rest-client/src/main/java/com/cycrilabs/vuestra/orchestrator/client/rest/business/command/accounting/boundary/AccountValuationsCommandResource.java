package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountValuationsCommandResource {
    /**
     * Sets the value of the account at a date, e.g. the estimated value of a property.
     */
    @POST
    ProcessResponseDTO<ValuationDTO> create(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<CreateValuationDTO> payload);

    @PATCH
    @Path("{id}")
    ProcessResponseDTO<Void> update(@PathParam("accountId") final UUID accountId,
            @PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateValuationDTO> payload);

    @POST
    @Path("{id}/delete")
    ProcessResponseDTO<Void> delete(@PathParam("accountId") final UUID accountId,
            @PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    /**
     * Confirms the actual balance of the account at a date, e.g. from a bank statement.
     */
    @POST
    @Path("reconcile")
    ProcessResponseDTO<ReconciliationDTO> reconcile(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final ProcessRequestDTO<ReconcileAccountDTO> payload);
}
