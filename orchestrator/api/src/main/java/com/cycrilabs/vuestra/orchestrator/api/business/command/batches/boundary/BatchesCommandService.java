package com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands of the batch management. They call batch-processing directly, without a process:
 * batch-processing checks the requests and controls the executions itself.
 */
public interface BatchesCommandService {
    BatchExecutionDTO start(final String jobName, @NotNull @Valid final StartBatchJobDTO request)
            throws DataNotFoundException;

    void stop(final long executionId) throws DataNotFoundException;

    BatchExecutionDTO restart(final long executionId) throws DataNotFoundException;
}
