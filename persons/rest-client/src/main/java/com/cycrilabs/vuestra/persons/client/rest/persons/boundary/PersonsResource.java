package com.cycrilabs.vuestra.persons.client.rest.persons.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.CreatePersonDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.persons.client.rest.persons.entity.PersonsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface PersonsResource {
    @POST
    PersonDTO create(@NotNull @Valid final CreatePersonDTO person,
            @BeanParam final ExecutionParamDTO executionParams);

    @GET
    ListDTO<PersonDTO> read(@Valid @BeanParam PersonsRequestParamDTO requestParams);

    @GET
    @Path("{id}")
    PersonDTO read(@PathParam("id") @NotNull final UUID id);

    @GET
    @Path("e-mail/{email}")
    PersonDTO readByEmail(@PathParam("email") @NotNull final String email);
}
