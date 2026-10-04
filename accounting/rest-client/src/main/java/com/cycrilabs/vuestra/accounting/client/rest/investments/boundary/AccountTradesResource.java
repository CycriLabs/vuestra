package com.cycrilabs.vuestra.accounting.client.rest.investments.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountTradesResource {
    @POST
    @Path("trades")
    TradeDTO create(@PathParam("accountId") final UUID accountId,
            @NotNull @Valid final CreateTradeDTO payload);

    @GET
    @Path("trades")
    ListDTO<TradeDTO> read(@PathParam("accountId") final UUID accountId);

    @DELETE
    @Path("trades/{id}")
    Response delete(@PathParam("id") final UUID id);

    @GET
    @Path("portfolio")
    PortfolioDTO portfolio(@PathParam("accountId") final UUID accountId);
}
