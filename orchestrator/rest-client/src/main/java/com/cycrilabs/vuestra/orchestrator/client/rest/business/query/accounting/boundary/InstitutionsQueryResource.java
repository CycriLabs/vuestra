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

import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface InstitutionsQueryResource {
    @GET
    ListDTO<InstitutionDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    @GET
    @Path("{id}")
    InstitutionDTO read(@PathParam("id") final UUID id);
}
