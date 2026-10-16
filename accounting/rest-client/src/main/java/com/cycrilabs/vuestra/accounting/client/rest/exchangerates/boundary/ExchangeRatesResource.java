package com.cycrilabs.vuestra.accounting.client.rest.exchangerates.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SyncExchangeRatesDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Exchange rates {@code 1 fromCurrency = rate toCurrency}, valid from their date on until the
 * next rate of the pair. Invalid input is answered with 400.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ExchangeRatesResource {
    /**
     * Creates the rate or replaces the rate of the same currency pair and date; the rate becomes
     * {@code MANUAL}, so the synchronization does not overwrite it. Both currencies are required
     * ISO 4217 codes and must differ, the rate must be positive. With {@code validateOnly=true},
     * nothing is saved.
     */
    @PUT
    ExchangeRateDTO set(@NotNull @Valid final SetExchangeRateDTO payload,
            @BeanParam final ExecutionParamDTO executionParams);

    @GET
    ListDTO<ExchangeRateDTO> read(@BeanParam @Valid final ExchangeRatesFilterParamDTO filter);

    /**
     * Starts the synchronization of the rates of the date range with the configured exchange-rate
     * server in the background and returns the started run with the status {@code RUNNING}; its
     * progress and result are read with {@code GET sync}. Without a body, the configured
     * look-back window up to today is synchronized. Answered with 503 if the synchronization is
     * disabled or another run is in progress. With {@code validateOnly=true}, only the request is
     * validated.
     */
    @POST
    @Path("sync")
    ExchangeRateSyncDTO synchronize(@Valid final SyncExchangeRatesDTO payload,
            @BeanParam final ExecutionParamDTO executionParams);

    /**
     * Reads the running or else the last finished synchronization since the start of the
     * application; 404 if none was started yet.
     */
    @GET
    @Path("sync")
    ExchangeRateSyncDTO readSync();

    @GET
    @Path("{id}")
    ExchangeRateDTO read(@PathParam("id") final UUID id);

    /**
     * Deletes the rate; the synchronization creates a deleted rate again if the server has it.
     * With {@code validateOnly=true}, nothing is deleted.
     */
    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id,
            @BeanParam final ExecutionParamDTO executionParams);
}
