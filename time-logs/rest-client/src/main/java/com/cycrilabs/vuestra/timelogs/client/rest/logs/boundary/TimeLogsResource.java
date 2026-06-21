package com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.UpdateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.entity.TimeLogRequestParamsDTO;

/**
 * REST API interface for time log operations.
 * <p>
 * Provides endpoints for managing time log entries, including creating, reading,
 * updating, and deleting time logs. Time logs track the time spent by users on specific business
 * entities (e.g., projects, tasks, issues) within various business modules.
 * </p>
 */
@Path("/time-logs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface TimeLogsResource {
    /**
     * Create a new time log entry.
     *
     * @param request the time log creation request
     * @return the created time log
     */
    @POST
    TimeLogDTO createTimeLog(@Valid CreateTimeLogDTO request);

    /**
     * Get a time log entry by ID.
     *
     * @param id the time log ID
     * @return the time log
     */
    @GET
    @Path("/{id}")
    TimeLogDTO getTimeLog(@PathParam("id") UUID id);

    /**
     * Update an existing time log entry.
     *
     * @param id the time log ID
     * @param request the update request
     * @return the updated time log
     */
    @PUT
    @Path("/{id}")
    Response updateTimeLog(@PathParam("id") UUID id, @Valid UpdateTimeLogDTO request);

    /**
     * Delete a time log entry.
     *
     * @param id the time log ID
     * @return no content response
     */
    @DELETE
    @Path("/{id}")
    Response deleteTimeLog(@PathParam("id") UUID id);

    /**
     * Get all time logs with optional filtering and pagination.
     *
     * @param queryParams query parameters for filtering and pagination
     * @return paginated list of time logs
     */
    @GET
    ListDTO<TimeLogDTO> getTimeLogs(@BeanParam TimeLogRequestParamsDTO queryParams);

    /**
     * Get time logs for the current authenticated user.
     *
     * @param queryParams query parameters for filtering and pagination
     * @return paginated list of time logs
     */
    @GET
    @Path("/my")
    ListDTO<TimeLogDTO> getMyTimeLogs(@BeanParam TimeLogRequestParamsDTO queryParams);
}
