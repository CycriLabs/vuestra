package com.cycrilabs.vuestra.orchestrator.web.business.command.batches.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary.BatchesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.batches.boundary.BatchesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class BatchesCommandResourceImpl implements BatchesCommandResource {
    private final BatchesCommandService service;

    @Override
    public BatchExecutionDTO start(final String jobName, final StartBatchJobDTO request) {
        return BatchErrors.answer(() -> service.start(jobName, request));
    }

    @Override
    public void stop(final long executionId) {
        BatchErrors.answer(() -> {
            service.stop(executionId);
            return null;
        });
    }

    @Override
    public BatchExecutionDTO restart(final long executionId) {
        return BatchErrors.answer(() -> service.restart(executionId));
    }
}
