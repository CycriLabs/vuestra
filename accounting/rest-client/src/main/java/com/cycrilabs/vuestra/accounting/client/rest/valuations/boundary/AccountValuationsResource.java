package com.cycrilabs.vuestra.accounting.client.rest.valuations.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.CreateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconcileAccountDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.client.rest.valuations.entity.ReconciliationParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountValuationsResource {
    @POST
    ValuationDTO create(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final CreateValuationDTO payload);

    @GET
    ListDTO<ValuationDTO> read(@PathParam("accountId") final UUID accountId);

    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") final UUID id, @NotNull final UpdateValuationDTO payload);

    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);

    /**
     * Compares the calculated balance at a date with the given balance.
     */
    @GET
    @Path("reconciliation")
    ReconciliationDTO previewReconciliation(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final ReconciliationParamDTO params);

    /**
     * Confirms the given balance at a date.
     */
    @POST
    @Path("reconcile")
    ReconciliationDTO reconcile(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final ReconcileAccountDTO payload);
}
