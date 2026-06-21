package com.cycrilabs.vuestra.orchestrator.web.business.query.timelogs.boundary;

import java.time.LocalDateTime;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary.TimeLogsSummaryQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.timelogs.boundary.TimeLogsSummaryQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsSummaryQueryResourceImpl implements TimeLogsSummaryQueryResource {
    private final TimeLogsSummaryQueryService service;

    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByUser(final String userId,
            final LocalDateTime startTime, final LocalDateTime endTime) {
        return service.getSummaryByUser(userId, startTime, endTime);
    }

    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByEntity(final String businessIdentifier,
            final String businessType, final String businessModule, final LocalDateTime startTime,
            final LocalDateTime endTime) {
        return service.getSummaryByEntity(businessIdentifier, businessType, businessModule,
                startTime, endTime);
    }

    @Override
    public ListDTO<TimeLogSummaryDTO> getMySummary(final LocalDateTime startTime,
            final LocalDateTime endTime) {
        return service.getMySummary(startTime, endTime);
    }
}
