package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.UpdateBatchScheduleProcess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskDeleteBatchSchedule extends ServiceTask {
    private final BatchSchedulesService schedulesService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID scheduleId = UUID.fromString(
                getVariable(UpdateBatchScheduleProcess.SCHEDULE_ID, String.class));
        BatchTaskErrors.reportAsValidationError(validateOnly, () -> {
            if (validateOnly) {
                schedulesService.validateExists(scheduleId);
            } else {
                schedulesService.delete(scheduleId);
            }
            return null;
        });
    }
}
