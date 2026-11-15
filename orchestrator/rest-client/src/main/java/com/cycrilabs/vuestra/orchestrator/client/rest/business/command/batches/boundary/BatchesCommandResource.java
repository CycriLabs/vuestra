package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.batches.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;

/**
 * Commands of the batch management, called directly without a process. Invalid requests are
 * answered with 400 and the code {@code INVALID_BATCH_REQUEST}, with one detail per problem,
 * unknown jobs and executions with 404.
 */
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface BatchesCommandResource {
    /**
     * Starts a job of the catalog in the background and returns the execution, usually with the
     * status {@code STARTING}. Rejected if a parameter is invalid or cannot be set manually, or
     * if the job is running and does not allow concurrent executions.
     */
    @POST
    @Path("jobs/{jobName}/start")
    BatchExecutionDTO start(@PathParam("jobName") final String jobName,
            @NotNull @Valid final StartBatchJobDTO request);
}
