package com.cycrilabs.vuestra.timelogs.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary.TimeLogsResource;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary.TimeLogsSummaryResource;

/**
 * Main API entry point for the Time Logs service.
 * <p>
 * Provides access to all time log related resources following the client-server separation pattern.
 * </p>
 */
@Path("/")
public interface Resources {
    /**
     * Access time logs resource for CRUD operations.
     *
     * @return the time logs resource
     */
    @Path("time-logs")
    TimeLogsResource timeLogs();

    /**
     * Access time log summary resource for reporting operations.
     *
     * @return the time log summary resource
     */
    @Path("time-logs-summary")
    TimeLogsSummaryResource timeLogsSummary();
}
