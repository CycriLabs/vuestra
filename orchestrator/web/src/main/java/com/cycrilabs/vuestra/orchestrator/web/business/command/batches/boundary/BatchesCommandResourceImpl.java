package com.cycrilabs.vuestra.orchestrator.web.business.command.batches.boundary;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary.BatchesCommandService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.batches.boundary.BatchesCommandResource;

@RequiredArgsConstructor
@RequestScoped
public class BatchesCommandResourceImpl implements BatchesCommandResource {
    private final BatchesCommandService service;

    @Override
    public ProcessResponseDTO<BatchExecutionDTO> start(final String jobName,
            final ProcessRequestDTO<StartBatchJobDTO> request) {
        return BatchErrors.answer(() -> service.start(jobName, request));
    }

    @Override
    public ProcessResponseDTO<Void> stop(final long executionId,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return BatchErrors.answer(() -> service.stop(executionId, request));
    }

    @Override
    public ProcessResponseDTO<BatchExecutionDTO> restart(final long executionId,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return BatchErrors.answer(() -> service.restart(executionId, request));
    }
}
