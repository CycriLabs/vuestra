package com.cycrilabs.vuestra.business.identifiers.client.rest.identifiers.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BusinessIdentifierGeneratorResource {
    @POST
    @Path("{patternId}")
    String create(@PathParam("patternId") final String patternId);

    @GET
    @Path("{patternId}")
    String read(@PathParam("patternId") final String patternId);
}
