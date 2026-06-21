package com.cycrilabs.vuestra.accounting.client.rest.institutions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface InstitutionsResource {
    @POST
    InstitutionDTO create(@NotNull @Valid final CreateInstitutionDTO payload);

    @GET
    ListDTO<InstitutionDTO> read(@BeanParam @Valid final ListRequestParamDTO listRequestParam);

    @GET
    @Path("{id}")
    InstitutionDTO read(@PathParam("id") final UUID id);

    @PATCH
    @Path("{id}")
    Response update(@PathParam("id") final UUID id,
            final @NotNull @Valid UpdateInstitutionDTO payload);
}

