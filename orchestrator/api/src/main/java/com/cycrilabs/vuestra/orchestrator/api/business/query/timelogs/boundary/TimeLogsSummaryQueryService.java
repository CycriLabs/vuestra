package com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary;

import java.time.LocalDateTime;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;

public interface TimeLogsSummaryQueryService {
    /**
     * Get time log summary by user.
     *
     * @param userId    the user ID
     * @param startTime filter by start time (from)
     * @param endTime   filter by end time (to)
     * @return list of time log summaries
     */
    ListDTO<TimeLogSummaryDTO> getSummaryByUser(String userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Get time log summary by business entity.
     *
     * @param businessIdentifier the business entity identifier
     * @param businessType       the business entity type
     * @param businessModule     the business module
     * @param startTime          filter by start time (from)
     * @param endTime            filter by end time (to)
     * @return list of time log summaries
     */
    ListDTO<TimeLogSummaryDTO> getSummaryByEntity(
            String businessIdentifier,
            String businessType,
            String businessModule,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * Get time log summary for the current authenticated user.
     *
     * @param startTime filter by start time (from)
     * @param endTime   filter by end time (to)
     * @return list of time log summaries
     */
    ListDTO<TimeLogSummaryDTO> getMySummary(LocalDateTime startTime, LocalDateTime endTime);
}
