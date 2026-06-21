package com.cycrilabs.vuestra.timelogs.web.logs.boundary;

import java.time.LocalDateTime;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.SecurityContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogSummaryService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary.TimeLogsSummaryResource;

/**
 * REST resource implementation for time log summary operations.
 * Delegates business logic to the controller layer.
 */
@RequiredArgsConstructor
@RequestScoped
public class TimeLogsSummaryResourceImpl implements TimeLogsSummaryResource {
    private final TimeLogSummaryService summaryController;
    private final SecurityContext securityContext;

    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByUser(final String userId,
            final LocalDateTime startDate,
            final LocalDateTime endDate) {
        return summaryController.getSummaryByUser(userId, startDate, endDate);
    }

    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByEntity(final String businessIdentifier,
            final String businessType, final String businessModule, final LocalDateTime startTime,
            final LocalDateTime endTime) {
        return summaryController.getSummaryByEntity(businessIdentifier, businessType,
                businessModule, startTime, endTime);
    }

    @Override
    public ListDTO<TimeLogSummaryDTO> getMySummary(final LocalDateTime startDate,
            final LocalDateTime endDate) {
        final String userId = getUserId();
        return summaryController.getSummaryByUser(userId, startDate, endDate);
    }

    /**
     * Get the current user ID from the security context.
     *
     * @return the user ID
     */
    private String getUserId() {
        if (securityContext != null && securityContext.getUserPrincipal() != null) {
            return securityContext.getUserPrincipal().getName();
        }
        // Default for non-authenticated contexts (e.g., testing)
        return "system";
    }
}
