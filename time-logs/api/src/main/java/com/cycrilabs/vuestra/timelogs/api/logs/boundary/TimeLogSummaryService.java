package com.cycrilabs.vuestra.timelogs.api.logs.boundary;

import java.time.LocalDateTime;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;

public interface TimeLogSummaryService {
    ListDTO<TimeLogSummaryDTO> getSummaryByUser(String userId, LocalDateTime startDate,
            LocalDateTime endDate);

    ListDTO<TimeLogSummaryDTO> getSummaryByEntity(String businessIdentifier, String businessType,
            String businessModule, LocalDateTime startTime, LocalDateTime endTime);
}
