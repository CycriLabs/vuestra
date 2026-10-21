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

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface SecuritiesCommandResource {
    @POST
    ProcessResponseDTO<SecurityDTO> create(
            @NotNull @Valid final ProcessRequestDTO<CreateSecurityDTO> payload);

    @PATCH
    @Path("{id}")
    ProcessResponseDTO<Void> update(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateSecurityDTO> payload);

    /**
     * Deletes the security together with its prices; a security with trades cannot be deleted.
     */
    @POST
    @Path("{id}/delete")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    /**
     * Sets the price of the security on a day; the holdings of all accounts with the security
     * are revalued.
     */
    @POST
    @Path("{id}/prices")
    ProcessResponseDTO<SecurityPriceDTO> setPrice(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<SetSecurityPriceDTO> payload);

    /**
     * Starts the synchronization of the prices of the given securities ({@code securityIds}) or,
     * without ids, of the watched securities with the configured market-data provider in the
     * background and returns the started run with the status {@code RUNNING}; its progress and
     * result are read with {@code GET /business/query/accounting/securities/prices/sync}.
     * Answered with 409 while another run is in progress and with 503 if market data is
     * disabled.
     */
    @POST
    @Path("prices/sync")
    ProcessResponseDTO<SecurityPriceSyncDTO> synchronizePrices(
            @NotNull @Valid final ProcessRequestDTO<SyncSecurityPricesDTO> payload);
}
