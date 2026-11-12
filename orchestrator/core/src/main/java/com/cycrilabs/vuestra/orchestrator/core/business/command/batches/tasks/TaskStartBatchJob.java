package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StartBatchJobProcess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskStartBatchJob extends ServiceTask {
    private final BatchExecutionsService executionsService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final String jobName = getVariable(StartBatchJobProcess.JOB_NAME, String.class);
        final StartBatchJobDTO payload = generalVariableAccessor.getPayload(StartBatchJobDTO.class);

        if (validateOnly) {
            BatchTaskErrors.reportAsValidationError(true, () -> {
                executionsService.validateStart(jobName, payload);
                return null;
            });
        } else {
            final BatchExecutionDTO execution = BatchTaskErrors.reportAsValidationError(false,
                    () -> executionsService.start(jobName, payload));
            generalVariableAccessor.setProcessResult(execution);
        }
    }
}
