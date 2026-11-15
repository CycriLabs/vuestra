package com.cycrilabs.vuestra.orchestrator.core.business.query.batches.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.executions.boundary.BatchExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionsFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.BatchJobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleNextExecutionsDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.batches.boundary.BatchesQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesQueryServiceImpl implements BatchesQueryService {
    private final BatchJobsService jobsService;
    private final BatchExecutionsService executionsService;
    private final BatchSchedulesService schedulesService;

    @Override
    public ListDTO<BatchJobDTO> readJobs() {
        final List<BatchJobDTO> jobs = jobsService.read();
        return new ListDTO<>(jobs, Long.valueOf(jobs.size()));
    }

    @Override
    public BatchJobDTO readJob(final String jobName) throws DataNotFoundException {
        return jobsService.read(jobName);
    }

    @Override
    public ListDTO<BatchExecutionDTO> readExecutions(final BatchExecutionsFilterDTO filter) {
        return executionsService.read(filter);
    }

    @Override
    public BatchExecutionDetailsDTO readExecution(final long executionId)
            throws DataNotFoundException {
        return executionsService.read(executionId);
    }

    @Override
    public ListDTO<BatchScheduleDTO> readSchedules(final BatchSchedulesFilterDTO filter) {
        return schedulesService.read(filter);
    }

    @Override
    public BatchScheduleDTO readSchedule(final UUID id) throws DataNotFoundException {
        return schedulesService.read(id);
    }

    @Override
    public BatchScheduleNextExecutionsDTO readNextExecutions(final String cronExpression,
            final String timeZone, final int count) {
        return schedulesService.nextExecutions(cronExpression, timeZone, count);
    }
}
