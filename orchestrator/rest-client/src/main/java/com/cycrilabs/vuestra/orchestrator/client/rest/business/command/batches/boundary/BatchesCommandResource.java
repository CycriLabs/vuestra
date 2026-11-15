package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.batches.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;

/**
 * Commands of the batch management, called directly without a process. Invalid requests are
 * answered with 400 and the code {@code INVALID_BATCH_REQUEST}, with one detail per problem,
 * unknown jobs, executions and schedules with 404.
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

    /**
     * Requests the stop of a running execution; the job stops at its next check. Rejected if the
     * execution is not running.
     */
    @POST
    @Path("executions/{executionId : \\d+}/stop")
    void stop(@PathParam("executionId") final long executionId);

    /**
     * Restarts a failed or stopped execution with its parameters as a new manual execution and
     * returns the new execution. Rejected if the execution is not the newest of its job instance,
     * did not fail or stop, or its job is running and does not allow concurrent executions.
     */
    @POST
    @Path("executions/{executionId : \\d+}/restart")
    BatchExecutionDTO restart(@PathParam("executionId") final long executionId);

    /**
     * Creates a schedule; while it is enabled, it starts its job whenever its cron expression
     * fires. Rejected if the name, job, cron expression, time zone or a parameter is invalid.
     */
    @POST
    @Path("schedules")
    BatchScheduleDTO createSchedule(@NotNull @Valid final CreateBatchScheduleDTO request);

    /**
     * Changes a schedule; its job cannot change. Rejected like a creation; 404 if there is no
     * such schedule.
     */
    @PUT
    @Path("schedules/{id}")
    BatchScheduleDTO updateSchedule(@PathParam("id") final UUID id,
            @NotNull @Valid final UpdateBatchScheduleDTO request);

    /**
     * Deletes a schedule; its executions stay in the history. 404 if there is no such schedule.
     */
    @DELETE
    @Path("schedules/{id}")
    void deleteSchedule(@PathParam("id") final UUID id);

    /**
     * Enables a schedule; 404 if there is no such schedule.
     */
    @POST
    @Path("schedules/{id}/enable")
    BatchScheduleDTO enableSchedule(@PathParam("id") final UUID id);

    /**
     * Disables a schedule; 404 if there is no such schedule.
     */
    @POST
    @Path("schedules/{id}/disable")
    BatchScheduleDTO disableSchedule(@PathParam("id") final UUID id);

    /**
     * Starts the job of a schedule now with its parameters, also if it is disabled; the execution
     * is manual and refers to the schedule. Rejected like a manual start; 404 if there is no such
     * schedule.
     */
    @POST
    @Path("schedules/{id}/execute")
    BatchExecutionDTO executeSchedule(@PathParam("id") final UUID id);
}
