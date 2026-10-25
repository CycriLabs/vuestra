package com.cycrilabs.vuestra.accounting.client.rest.investments.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SyncSecurityPricesDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.PeriodParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.SecuritiesFilterParamDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface SecuritiesResource {
    @POST
    SecurityDTO create(@NotNull @Valid final CreateSecurityDTO payload);

    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") final UUID id,
            @NotNull @Valid final UpdateSecurityDTO payload);

    /**
     * Deletes the security together with its prices and its watchlist entry; a security with
     * trades cannot be deleted.
     */
    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);

    @GET
    ListDTO<SecurityDTO> read(@BeanParam final SecuritiesFilterParamDTO filter);

    @GET
    @Path("{id}")
    SecurityDTO read(@PathParam("id") final UUID id);

    /**
     * Reads the URL of the icon of the security, e.g. its company logo, with the configured icon
     * provider; the URL is {@code null} if no icon is available. Clients load the image from the
     * URL directly and need a fallback, since the image itself can be missing.
     */
    @GET
    @Path("{id}/icon")
    SecurityIconDTO readIcon(@PathParam("id") final UUID id);

    /**
     * Starts the synchronization of the prices of the given securities ({@code securityIds}) or,
     * without a body or ids, of the watched securities with the configured market-data provider
     * in the background and answers 202 with the started run in the status {@code RUNNING}; its
     * progress and result are read with {@code GET prices/sync}. Answered with 409 while another
     * run is in progress and with 503 if market data is disabled. With {@code validateOnly=true},
     * only the request is validated and answered with 204.
     */
    @POST
    @Path("prices/sync")
    Response synchronizePrices(final SyncSecurityPricesDTO payload,
            @BeanParam final ExecutionParamDTO executionParams);

    /**
     * Reads the running or else the last finished price synchronization, scheduled or manual,
     * since the start of the application; 404 if none was started yet.
     */
    @GET
    @Path("prices/sync")
    SecurityPriceSyncDTO readPriceSync();

    @PUT
    @Path("{id}/prices")
    SecurityPriceDTO setPrice(@PathParam("id") final UUID id,
            @NotNull @Valid final SetSecurityPriceDTO payload);

    @GET
    @Path("{id}/prices")
    ListDTO<SecurityPriceDTO> readPrices(@PathParam("id") final UUID id,
            @BeanParam final PeriodParamDTO period);

    @GET
    @Path("{id}/fundamentals")
    SecurityFundamentalsDTO readFundamentals(@PathParam("id") final UUID id);
}
