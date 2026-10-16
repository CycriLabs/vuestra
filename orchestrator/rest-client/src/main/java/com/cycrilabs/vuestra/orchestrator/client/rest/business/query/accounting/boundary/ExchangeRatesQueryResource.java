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

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ExchangeRatesQueryResource {
    /**
     * Lists the rates; see {@link ExchangeRatesFilterParamDTO} for the filters and sort fields.
     * An invalid filter is answered with 400.
     */
    @GET
    ListDTO<ExchangeRateDTO> read(@BeanParam @Valid final ExchangeRatesFilterParamDTO filter);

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
}
