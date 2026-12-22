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

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountDTO;
import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AccountsQueryResource {
    @GET
    ListDTO<AccountDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParamDTO);

    @GET
    @Path("{id}")
    AccountDTO read(@PathParam("id") final UUID id);

    /**
     * Owner, visibility and entries of an account; 403 without the permission {@code MANAGE}.
     */
    @GET
    @Path("{id}/access")
    AccessDTO readAccess(@PathParam("id") final UUID id);
}
