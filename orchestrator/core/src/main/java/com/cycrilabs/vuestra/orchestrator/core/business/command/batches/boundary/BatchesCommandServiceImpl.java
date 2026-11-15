package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary.BatchesCommandService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesCommandServiceImpl implements BatchesCommandService {
    private final BatchExecutionsService executionsService;

    @Override
    public BatchExecutionDTO start(final String jobName, final StartBatchJobDTO request)
            throws DataNotFoundException {
        return executionsService.start(jobName, request);
    }

    @Override
    public void stop(final long executionId) throws DataNotFoundException {
        executionsService.stop(executionId);
    }

    @Override
    public BatchExecutionDTO restart(final long executionId) throws DataNotFoundException {
        return executionsService.restart(executionId);
    }
}
