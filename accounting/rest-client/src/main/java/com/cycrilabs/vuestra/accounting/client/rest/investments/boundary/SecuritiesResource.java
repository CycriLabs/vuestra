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
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.PeriodParamDTO;
import com.cycrilabs.vuestra.accounting.client.rest.investments.entity.SecuritiesFilterParamDTO;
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
