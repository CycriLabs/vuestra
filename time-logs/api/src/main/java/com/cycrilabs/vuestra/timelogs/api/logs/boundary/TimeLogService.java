package com.cycrilabs.vuestra.timelogs.api.logs.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.UpdateTimeLogDTO;

public interface TimeLogService {
    TimeLogDTO createTimeLog(CreateTimeLogDTO request);

    TimeLogDTO getTimeLog(UUID id);

    TimeLogDTO updateTimeLog(UUID id, UpdateTimeLogDTO request);

    boolean deleteTimeLog(UUID id);

    ListDTO<TimeLogDTO> getTimeLogs(TimeLogRequestDTO queryParams);
}
