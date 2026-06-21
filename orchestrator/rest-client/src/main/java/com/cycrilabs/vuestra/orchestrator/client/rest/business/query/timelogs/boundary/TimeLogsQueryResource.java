package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.timelogs.boundary;

import java.util.UUID;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.entity.TimeLogRequestParamsDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TimeLogsQueryResource {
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
