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
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

/**
 * Commands of the batch management. Invalid requests are answered with 400 and the code
 * {@code VALIDATION_ERROR}, unknown jobs and executions with 404.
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
    ProcessResponseDTO<BatchExecutionDTO> start(@PathParam("jobName") final String jobName,
            @NotNull @Valid final ProcessRequestDTO<StartBatchJobDTO> request);
}
