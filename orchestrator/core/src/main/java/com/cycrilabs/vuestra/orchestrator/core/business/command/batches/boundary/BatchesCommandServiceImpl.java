package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.batches.boundary.BatchesCommandService;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesCommandServiceImpl implements BatchesCommandService {
    private final BatchExecutionsService executionsService;
    private final BatchSchedulesService schedulesService;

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

    @Override
    public BatchScheduleDTO createSchedule(final CreateBatchScheduleDTO request) {
        return schedulesService.create(request);
    }

    @Override
    public BatchScheduleDTO updateSchedule(final UUID id, final UpdateBatchScheduleDTO request)
            throws DataNotFoundException {
        return schedulesService.update(id, request);
    }

    @Override
    public void deleteSchedule(final UUID id) throws DataNotFoundException {
        schedulesService.delete(id);
    }

    @Override
    public BatchScheduleDTO setScheduleEnabled(final UUID id, final boolean enabled)
            throws DataNotFoundException {
        return schedulesService.setEnabled(id, enabled);
    }

    @Override
    public BatchExecutionDTO executeSchedule(final UUID id) throws DataNotFoundException {
        return schedulesService.execute(id);
    }
}
