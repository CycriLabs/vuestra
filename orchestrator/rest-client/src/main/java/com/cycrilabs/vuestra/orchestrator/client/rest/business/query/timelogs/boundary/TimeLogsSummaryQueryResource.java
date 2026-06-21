package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.timelogs.boundary;

import java.time.LocalDateTime;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TimeLogsSummaryQueryResource {
    /**
     * Get time log summary by user.
     *
     * @param userId the user ID
     * @param startTime filter by start time (from)
     * @param endTime filter by end time (to)
     * @return list of time log summaries
     */
    @GET
    @Path("/by-user")
    ListDTO<TimeLogSummaryDTO> getSummaryByUser(
            @QueryParam("userId") String userId,
            @QueryParam("startTime") LocalDateTime startTime,
            @QueryParam("endTime") LocalDateTime endTime
    );

    /**
     * Get time log summary by business entity.
     *
     * @param businessIdentifier the business entity identifier
     * @param businessType the business entity type
     * @param businessModule the business module
     * @param startTime filter by start time (from)
     * @param endTime filter by end time (to)
     * @return list of time log summaries
     */
    @GET
    @Path("/by-entity")
    ListDTO<TimeLogSummaryDTO> getSummaryByEntity(
            @QueryParam("businessIdentifier") String businessIdentifier,
            @QueryParam("businessType") String businessType,
            @QueryParam("businessModule") String businessModule,
            @QueryParam("startTime") LocalDateTime startTime,
            @QueryParam("endTime") LocalDateTime endTime
    );

    /**
     * Get time log summary for the current authenticated user.
     *
     * @param startTime filter by start time (from)
     * @param endTime filter by end time (to)
     * @return list of time log summaries
     */
    @GET
    @Path("/my")
    ListDTO<TimeLogSummaryDTO> getMySummary(
            @QueryParam("startTime") LocalDateTime startTime,
            @QueryParam("endTime") LocalDateTime endTime
    );
}
