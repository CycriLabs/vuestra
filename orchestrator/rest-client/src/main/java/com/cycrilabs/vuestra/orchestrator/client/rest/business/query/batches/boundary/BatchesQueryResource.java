package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.batches.boundary;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.client.rest.executions.entity.BatchExecutionsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Queries of the batch management: the job catalog and the execution history.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BatchesQueryResource {
    /**
     * Lists all jobs of the catalog with their parameter definitions, sorted by display name.
     */
    @GET
    @Path("jobs")
    ListDTO<BatchJobDTO> readJobs();

    /**
     * Reads one job of the catalog; 404 if there is no job with that name.
     */
    @GET
    @Path("jobs/{jobName}")
    BatchJobDTO readJob(@PathParam("jobName") final String jobName);

    /**
     * Lists the executions of all jobs; see {@link BatchExecutionsFilterParamDTO} for the filters
     * and sort fields. An invalid filter or sort field is answered with 400.
     */
    @GET
    @Path("executions")
    ListDTO<BatchExecutionDTO> readExecutions(
            @BeanParam @Valid final BatchExecutionsFilterParamDTO filter);

    /**
     * Reads an execution with its parameters, steps, failure and statistics; 404 if there is no
     * such execution.
     */
    @GET
    @Path("executions/{executionId : \\d+}")
    BatchExecutionDetailsDTO readExecution(@PathParam("executionId") final long executionId);
}
