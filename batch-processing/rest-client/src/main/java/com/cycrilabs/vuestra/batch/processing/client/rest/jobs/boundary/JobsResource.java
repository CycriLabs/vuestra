package com.cycrilabs.vuestra.batch.processing.client.rest.jobs.boundary;

import java.util.Properties;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("jobs")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public interface JobsResource {
    @Path("{jobXmlName}/start")
    @POST
    Response start(@PathParam("jobXmlName") final String jobXmlName, @Context final UriInfo uriInfo,
            final Properties jobParamsAsProps);
}
