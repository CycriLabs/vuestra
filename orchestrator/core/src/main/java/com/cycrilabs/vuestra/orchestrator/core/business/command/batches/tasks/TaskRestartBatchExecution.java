package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.batches.control.StopBatchExecutionProcess;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskRestartBatchExecution extends ServiceTask {
    private final BatchExecutionsService executionsService;

    @Override
    protected void execute() throws DataNotFoundException {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final long executionId =
                getVariable(StopBatchExecutionProcess.EXECUTION_ID, Long.class).longValue();
        if (validateOnly) {
            BatchTaskErrors.reportAsValidationError(true, () -> {
                executionsService.validateRestart(executionId);
                return null;
            });
        } else {
            final BatchExecutionDTO execution = BatchTaskErrors.reportAsValidationError(false,
                    () -> executionsService.restart(executionId));
            generalVariableAccessor.setProcessResult(execution);
        }
    }
}
