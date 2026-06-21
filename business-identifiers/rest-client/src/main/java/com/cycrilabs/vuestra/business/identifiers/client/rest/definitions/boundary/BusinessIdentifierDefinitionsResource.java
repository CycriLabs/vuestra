package com.cycrilabs.vuestra.business.identifiers.client.rest.definitions.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.BusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.jax.rs.ext.params.ExecutionParamDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BusinessIdentifierDefinitionsResource {
    @POST
    BusinessIdentifierDefinitionDTO create(
            @NotNull @Valid final CreateBusinessIdentifierDefinitionDTO payload,
            @BeanParam final ExecutionParamDTO executionParams);

    @GET
    @Path("{patternId}")
    BusinessIdentifierDefinitionDTO read(@PathParam("patternId") final String patternId);

    @DELETE
    @Path("{patternId}")
    Response delete(@PathParam("patternId") final String patternId);
}
