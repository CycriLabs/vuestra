package com.cycrilabs.vuestra.orchestrator.core.business.query.timelogs.boundary;

import java.time.Instant;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary.TimeLogsSummaryQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.timelogs.control.TimeLogUser;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogSummaryService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsSummaryQueryServiceImpl implements TimeLogsSummaryQueryService {
    private final TimeLogSummaryService service;
    private final AuthenticatedUser user;

    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByUser(final String userId,
            final Instant startTime,
            final Instant endTime) {
        return service.getSummaryByUser(userId, startTime, endTime);
    }

    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByEntity(final String businessIdentifier,
            final String businessType, final String businessModule, final Instant startTime,
            final Instant endTime) {
        return service.getSummaryByEntity(businessIdentifier, businessType, businessModule,
                startTime, endTime);
    }

    @Override
    public ListDTO<TimeLogSummaryDTO> getMySummary(final Instant startTime,
            final Instant endTime) {
        final String userId = TimeLogUser.getId(user);
        if (userId == null) {
            return new ListDTO<>(List.of(), 0L);
        }
        return service.getSummaryByUser(userId, startTime, endTime);
    }
}
