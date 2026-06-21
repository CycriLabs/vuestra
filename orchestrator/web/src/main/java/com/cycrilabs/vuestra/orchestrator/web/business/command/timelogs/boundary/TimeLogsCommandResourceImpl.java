package com.cycrilabs.vuestra.orchestrator.web.business.command.timelogs.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.timelogs.boundary.TimeLogsCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.timelogs.boundary.TimeLogsCommandResource;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsCommandResourceImpl implements TimeLogsCommandResource {
    private final TimeLogsCommandService service;

    @Override
    public ProcessResponseDTO<TimeLogDTO> createTimeLog(
            final ProcessRequestDTO<CreateTimeLogDTO> request) {
        return service.createTimeLog(request);
    }
}
