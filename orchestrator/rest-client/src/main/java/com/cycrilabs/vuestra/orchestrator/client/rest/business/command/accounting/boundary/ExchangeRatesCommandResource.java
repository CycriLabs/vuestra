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

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

/**
 * Commands on exchange rates {@code 1 fromCurrency = rate toCurrency}. Invalid requests are
 * answered with 400 and the code {@code VALIDATION_ERROR}.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ExchangeRatesCommandResource {
    /**
     * Creates the rate or replaces the rate of the same currency pair and date; the rate becomes
     * {@code MANUAL}, so the synchronization does not overwrite it. Both currencies are required
     * ISO 4217 codes and must differ, the rate must be positive.
     */
    @POST
    ProcessResponseDTO<ExchangeRateDTO> set(
            @NotNull @Valid final ProcessRequestDTO<SetExchangeRateDTO> payload);

    /**
     * Starts the synchronization of the rates of the date range ({@code startDate},
     * {@code endDate}, both optional) with the configured exchange-rate server in the background
     * and returns the started run with the status {@code RUNNING}; its progress and result are
     * read with {@code GET /business/query/accounting/exchange-rates/sync}. Answered with 400 if
     * the range is invalid, with 409 while another run is in progress and with 503 if the
     * synchronization is disabled.
     */
    @POST
    @Path("sync")
    ExchangeRateSyncDTO synchronize(
            @NotNull @Valid final SyncExchangeRatesDTO payload);

    @POST
    @Path("{id}/delete")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);
}
