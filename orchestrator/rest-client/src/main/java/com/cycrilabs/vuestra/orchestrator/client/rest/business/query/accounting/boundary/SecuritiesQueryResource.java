package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.PeriodParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.SecuritiesFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface SecuritiesQueryResource {
    @GET
    ListDTO<SecurityDTO> read(@BeanParam final SecuritiesFilterParamDTO filter);

    /**
     * Reads the running or else the last finished price synchronization, scheduled or manual,
     * since the start of the application; 404 if none was started yet.
     */
    @GET
    @Path("prices/sync")
    SecurityPriceSyncDTO readPriceSync();

    @GET
    @Path("{id}")
    SecurityDTO read(@PathParam("id") final UUID id);

    /**
     * Reads the URL of the icon of the security, e.g. its company logo; the URL is {@code null}
     * if no icon is available. Clients load the image from the URL directly and need a fallback,
     * since the image itself can be missing.
     */
    @GET
    @Path("{id}/icon")
    SecurityIconDTO readIcon(@PathParam("id") final UUID id);

    @GET
    @Path("{id}/prices")
    ListDTO<SecurityPriceDTO> readPrices(@PathParam("id") final UUID id,
            @BeanParam final PeriodParamDTO period);

    @GET
    @Path("{id}/fundamentals")
    SecurityFundamentalsDTO readFundamentals(@PathParam("id") final UUID id);
}
