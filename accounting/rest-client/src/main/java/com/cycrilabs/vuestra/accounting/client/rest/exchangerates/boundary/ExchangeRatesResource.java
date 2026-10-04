package com.cycrilabs.vuestra.accounting.client.rest.exchangerates.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.client.rest.exchangerates.entity.ExchangeRatesFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface ExchangeRatesResource {
    /**
     * Creates the rate or replaces the rate of the same currency pair and date.
     */
    @PUT
    ExchangeRateDTO set(@NotNull @Valid final SetExchangeRateDTO payload);

    @GET
    ListDTO<ExchangeRateDTO> read(@BeanParam @Valid final ExchangeRatesFilterParamDTO filter);

    @GET
    @Path("{id}")
    ExchangeRateDTO read(@PathParam("id") final UUID id);

    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);
}
