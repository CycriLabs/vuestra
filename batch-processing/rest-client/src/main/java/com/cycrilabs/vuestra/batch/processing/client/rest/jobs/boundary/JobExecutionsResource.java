package com.cycrilabs.vuestra.batch.processing.client.rest.jobs.boundary;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.JobExecutionDTO;

@Path("job-executions")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public interface JobExecutionsResource {
    /**
     * Gets the job execution by its id.
     *
     * @param jobExecutionId job execution id
     * @param uriInfo {@link jakarta.ws.rs.core.UriInfo}
     * @return the job execution with {@code jobExecutionId}
     */
    @GET
    @Path("{jobExecutionId : \\d+}")
    JobExecutionDTO getJobExecution(@PathParam("jobExecutionId") final long jobExecutionId,
            @Context final UriInfo uriInfo);
}
