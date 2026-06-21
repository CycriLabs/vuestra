package com.cycrilabs.vuestra.timelogs.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.timelogs.client.rest.Resources;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary.TimeLogsResource;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary.TimeLogsSummaryResource;

/**
 * Implementation of the main API entry point for the Time Logs service.
 */
@RequiredArgsConstructor
@RequestScoped
public class ResourcesImpl implements Resources {
    private final TimeLogsResource timeLogsResource;
    private final TimeLogsSummaryResource timeLogsSummaryResource;

    @Override
    public TimeLogsResource timeLogs() {
        return timeLogsResource;
    }

    @Override
    public TimeLogsSummaryResource timeLogsSummary() {
        return timeLogsSummaryResource;
    }
}
