package com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;

public interface TimeLogsQueryService {
    /**
     * Get a time log entry by ID.
     *
     * @param id the time log ID
     * @return the time log
     */
    TimeLogDTO getTimeLog(UUID id);

    /**
     * Get all time logs with optional filtering and pagination.
     *
     * @param queryParams query parameters for filtering and pagination
     * @return paginated list of time logs
     */
    ListDTO<TimeLogDTO> getTimeLogs(TimeLogRequestDTO queryParams);

    /**
     * Get time logs for the current authenticated user.
     *
     * @param queryParams query parameters for filtering and pagination
     * @return paginated list of time logs
     */
    ListDTO<TimeLogDTO> getMyTimeLogs(TimeLogRequestDTO queryParams);
}
