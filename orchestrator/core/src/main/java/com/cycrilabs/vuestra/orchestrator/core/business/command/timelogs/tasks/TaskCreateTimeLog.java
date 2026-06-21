package com.cycrilabs.vuestra.orchestrator.core.business.command.timelogs.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateTimeLog extends ServiceTask {
    private final TimeLogService timeLogService;

    @Override
    protected void execute() {
        final CreateTimeLogDTO payload = generalVariableAccessor.getPayload(CreateTimeLogDTO.class);
        payload.setCreator(generalVariableAccessor.getCreator());
        payload.setUserId(generalVariableAccessor.getCreator());
        final TimeLogDTO timeLog = timeLogService.createTimeLog(payload);
        generalVariableAccessor.setProcessResult(timeLog);
    }
}
