package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateBatchSchedule extends ServiceTask {
    private final BatchSchedulesService schedulesService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final CreateBatchScheduleDTO payload =
                generalVariableAccessor.getPayload(CreateBatchScheduleDTO.class);
        if (validateOnly) {
            BatchTaskErrors.reportAsValidationError(true, () -> {
                schedulesService.validateCreate(payload);
                return null;
            });
        } else {
            final BatchScheduleDTO schedule = BatchTaskErrors.reportAsValidationError(false,
                    () -> schedulesService.create(payload));
            generalVariableAccessor.setProcessResult(schedule);
        }
    }
}
