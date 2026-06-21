package com.cycrilabs.vuestra.orchestrator.api.business.command.timelogs.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;

public interface TimeLogsCommandService {
    /**
     * Create a new time log entry.
     *
     * @param request the time log creation request
     * @return the created time log
     */
    ProcessResponseDTO<TimeLogDTO> createTimeLog(
            @NotNull @Valid ProcessRequestDTO<CreateTimeLogDTO> request);
}
