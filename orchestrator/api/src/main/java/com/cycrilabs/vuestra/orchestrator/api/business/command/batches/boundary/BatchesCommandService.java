package com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

public interface BatchesCommandService {
    ProcessResponseDTO<BatchExecutionDTO> start(final String jobName,
            @NotNull @Valid final ProcessRequestDTO<StartBatchJobDTO> request);

    ProcessResponseDTO<Void> stop(final long executionId,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request);

    ProcessResponseDTO<BatchExecutionDTO> restart(final long executionId,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request);
}
