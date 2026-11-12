package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.batches.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleNextExecutionsDTO;
import com.cycrilabs.vuestra.batch.processing.client.rest.executions.entity.BatchExecutionsFilterParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Queries of the batch management: the job catalog, the execution history and the schedules.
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

    /**
     * Lists the schedules, sorted by name; not paged.
     *
     * @param jobName only the schedules of this job
     * @param enabled only enabled or only disabled schedules
     */
    @GET
    @Path("schedules")
    ListDTO<BatchScheduleDTO> readSchedules(@QueryParam("jobName") final String jobName,
            @QueryParam("enabled") final Boolean enabled);

    /**
     * Computes the next times a cron expression fires, as a preview while editing a schedule;
     * 400 with a message if the cron expression, the time zone or the count is invalid.
     *
     * @param count how many times, 1 to 10
     */
    @GET
    @Path("schedules/next-executions")
    BatchScheduleNextExecutionsDTO readNextExecutions(
            @QueryParam("cronExpression") final String cronExpression,
            @QueryParam("timeZone") final String timeZone,
            @QueryParam("count") @DefaultValue("5") final int count);

    /**
     * Reads a schedule with its next and last execution; 404 if there is no such schedule.
     */
    @GET
    @Path("schedules/{id}")
    BatchScheduleDTO readSchedule(@PathParam("id") final UUID id);
}
