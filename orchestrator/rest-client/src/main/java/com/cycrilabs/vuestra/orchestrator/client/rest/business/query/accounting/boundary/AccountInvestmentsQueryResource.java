package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountInvestmentsQueryResource {
    @GET
    @Path("trades")
    ListDTO<TradeDTO> readTrades(@PathParam("accountId") final UUID accountId);

    /**
     * Current holdings with market value, cost basis, gains and allocation.
     */
    @GET
    @Path("portfolio")
    PortfolioDTO portfolio(@PathParam("accountId") final UUID accountId);
}
