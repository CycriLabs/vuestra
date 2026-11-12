package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.SetBatchScheduleEnabledProcess;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.UpdateBatchScheduleProcess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskSetBatchScheduleEnabled extends ServiceTask {
    private final BatchSchedulesService schedulesService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID scheduleId = UUID.fromString(
                getVariable(UpdateBatchScheduleProcess.SCHEDULE_ID, String.class));
        final boolean enabled =
                getVariable(SetBatchScheduleEnabledProcess.ENABLED, Boolean.class).booleanValue();
        if (validateOnly) {
            BatchTaskErrors.reportAsValidationError(true, () -> {
                schedulesService.validateExists(scheduleId);
                return null;
            });
        } else {
            final BatchScheduleDTO schedule = BatchTaskErrors.reportAsValidationError(false,
                    () -> schedulesService.setEnabled(scheduleId, enabled));
            generalVariableAccessor.setProcessResult(schedule);
        }
    }
}
