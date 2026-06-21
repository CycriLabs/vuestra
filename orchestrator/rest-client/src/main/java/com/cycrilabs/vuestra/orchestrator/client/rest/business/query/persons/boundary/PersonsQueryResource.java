package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.persons.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.client.rest.persons.entity.PersonsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface PersonsQueryResource {
    @GET
    @Path("{id}")
    PersonDTO read(@PathParam("id") final @NotNull UUID id);

    @GET
    ListDTO<PersonDTO> read(@BeanParam @Valid final PersonsRequestParamDTO requestParams);
}
