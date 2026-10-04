package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.ReconciliationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.client.rest.valuations.entity.ReconciliationParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountValuationsQueryResource {
    @GET
    ListDTO<ValuationDTO> read(@PathParam("accountId") final UUID accountId);

    /**
     * Compares the calculated balance at a date with the given balance without changing
     * anything.
     */
    @GET
    @Path("reconciliation")
    ReconciliationDTO previewReconciliation(@PathParam("accountId") final UUID accountId,
            @BeanParam @Valid final ReconciliationParamDTO params);
}
