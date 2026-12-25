package com.cycrilabs.vuestra.timelogs.api.logs.boundary;

import java.time.Instant;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;

public interface TimeLogSummaryService {
    ListDTO<TimeLogSummaryDTO> getSummaryByUser(String userId, Instant startDate,
            Instant endDate);

    ListDTO<TimeLogSummaryDTO> getSummaryByEntity(String businessIdentifier, String businessType,
            String businessModule, Instant startTime, Instant endTime);
}
