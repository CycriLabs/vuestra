package com.cycrilabs.vuestra.orchestrator.core.business.command.timelogs.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.timelogs.boundary.TimeLogsCommandService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.timelogs.control.CreateTimeLogProcess;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsCommandServiceImpl implements TimeLogsCommandService {
    private final ProcessStarter processStarter;

    @Override
    public ProcessResponseDTO<TimeLogDTO> createTimeLog(
            final ProcessRequestDTO<CreateTimeLogDTO> request) {
        return processStarter.startProcess(CreateTimeLogProcess.class, request);
    }
}
