package com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Commands of the batch management. They call batch-processing directly, without a process:
 * batch-processing checks the requests and controls the executions and schedules itself.
 */
public interface BatchesCommandService {
    BatchExecutionDTO start(final String jobName, @NotNull @Valid final StartBatchJobDTO request)
            throws DataNotFoundException;

    void stop(final long executionId) throws DataNotFoundException;

    BatchExecutionDTO restart(final long executionId) throws DataNotFoundException;

    BatchScheduleDTO createSchedule(@NotNull @Valid final CreateBatchScheduleDTO request);

    BatchScheduleDTO updateSchedule(final UUID id,
            @NotNull @Valid final UpdateBatchScheduleDTO request) throws DataNotFoundException;

    void deleteSchedule(final UUID id) throws DataNotFoundException;

    BatchScheduleDTO setScheduleEnabled(final UUID id, final boolean enabled)
            throws DataNotFoundException;

    BatchExecutionDTO executeSchedule(final UUID id) throws DataNotFoundException;
}
