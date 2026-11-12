package com.cycrilabs.vuestra.orchestrator.web.business.command.batches.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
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

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> createSchedule(
            final ProcessRequestDTO<CreateBatchScheduleDTO> request) {
        return BatchErrors.answer(() -> service.createSchedule(request));
    }

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> updateSchedule(final UUID id,
            final ProcessRequestDTO<UpdateBatchScheduleDTO> request) {
        return BatchErrors.answer(() -> service.updateSchedule(id, request));
    }

    @Override
    public ProcessResponseDTO<Void> deleteSchedule(final UUID id) {
        return BatchErrors.answer(() -> service.deleteSchedule(id));
    }

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> enableSchedule(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return BatchErrors.answer(() -> service.setScheduleEnabled(id, true, request));
    }

    @Override
    public ProcessResponseDTO<BatchScheduleDTO> disableSchedule(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return BatchErrors.answer(() -> service.setScheduleEnabled(id, false, request));
    }

    @Override
    public ProcessResponseDTO<BatchExecutionDTO> executeSchedule(final UUID id,
            final ProcessRequestDTO<EmptyDataDTO> request) {
        return BatchErrors.answer(() -> service.executeSchedule(id, request));
    }
}
