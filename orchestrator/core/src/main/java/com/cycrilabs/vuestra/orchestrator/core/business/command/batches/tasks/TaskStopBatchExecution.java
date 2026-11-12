package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StopBatchExecutionProcess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskStopBatchExecution extends ServiceTask {
    private final BatchExecutionsService executionsService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final long executionId =
                getVariable(StopBatchExecutionProcess.EXECUTION_ID, Long.class).longValue();
        BatchTaskErrors.reportAsValidationError(validateOnly, () -> {
            if (validateOnly) {
                executionsService.validateStop(executionId);
            } else {
                executionsService.stop(executionId);
            }
            return null;
        });
    }
}
