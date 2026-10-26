package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSyncDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.SyncEarningsDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface EarningsCommandResource {
    /**
     * Starts the synchronization of the earnings of the watched and held securities with the
     * configured earnings data provider in the background and returns the started run with the
     * status {@code RUNNING}; its progress and result are read with
     * {@code GET /business/query/accounting/earnings/sync}. With {@code force: true}, securities
     * synchronized within the refresh interval are synchronized as well. Answered with 409 while
     * another run is in progress and with 503 if earnings data is disabled or the provider is not
     * configured, e.g. has no API key.
     */
    @POST
    @Path("sync")
    ProcessResponseDTO<EarningsSyncDTO> synchronize(
            @NotNull @Valid final ProcessRequestDTO<SyncEarningsDTO> payload);
}
