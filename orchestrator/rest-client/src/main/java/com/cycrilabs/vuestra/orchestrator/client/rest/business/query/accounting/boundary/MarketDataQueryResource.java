package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.client.rest.marketdata.entity.InstrumentsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface MarketDataQueryResource {
    @GET
    @Path("instruments")
    ListDTO<InstrumentDTO> searchInstruments(@BeanParam final InstrumentsFilterParamDTO filter);

    @GET
    @Path("instruments/{symbol}")
    InstrumentDTO readInstrument(@PathParam("symbol") final String symbol);
}
