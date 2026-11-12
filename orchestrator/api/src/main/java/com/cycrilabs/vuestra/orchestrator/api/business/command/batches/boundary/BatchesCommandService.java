package com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface BatchesCommandService {
    ProcessResponseDTO<BatchExecutionDTO> start(final String jobName,
            @NotNull @Valid final ProcessRequestDTO<StartBatchJobDTO> request);

    ProcessResponseDTO<Void> stop(final long executionId,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request);

    ProcessResponseDTO<BatchExecutionDTO> restart(final long executionId,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request);

    ProcessResponseDTO<BatchScheduleDTO> createSchedule(
            @NotNull @Valid final ProcessRequestDTO<CreateBatchScheduleDTO> request);

    ProcessResponseDTO<BatchScheduleDTO> updateSchedule(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<UpdateBatchScheduleDTO> request)
            throws DataNotFoundException;

    ProcessResponseDTO<Void> deleteSchedule(final UUID id) throws DataNotFoundException;

    ProcessResponseDTO<BatchScheduleDTO> setScheduleEnabled(final UUID id, final boolean enabled,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request)
            throws DataNotFoundException;

    ProcessResponseDTO<BatchExecutionDTO> executeSchedule(final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> request)
            throws DataNotFoundException;
}
