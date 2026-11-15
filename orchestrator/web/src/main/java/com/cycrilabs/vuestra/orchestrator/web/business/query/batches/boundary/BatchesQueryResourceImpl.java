package com.cycrilabs.vuestra.orchestrator.web.business.query.batches.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleNextExecutionsDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.batch.processing.client.rest.executions.entity.BatchExecutionsFilterParamDTO;
import com.cycrilabs.vuestra.batch.processing.client.rest.executions.entity.BatchExecutionsFilterParamMapper;
import com.cycrilabs.vuestra.orchestrator.api.business.query.batches.boundary.BatchesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.batches.boundary.BatchesQueryResource;
import com.cycrilabs.vuestra.orchestrator.web.business.command.batches.boundary.BatchErrors;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class BatchesQueryResourceImpl implements BatchesQueryResource {
    private final BatchesQueryService service;

    @Override
    public ListDTO<BatchJobDTO> readJobs() {
        return service.readJobs();
    }

    @Override
    public BatchJobDTO readJob(final String jobName) {
        try {
            return service.readJob(jobName);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<BatchExecutionDTO> readExecutions(final BatchExecutionsFilterParamDTO filter) {
        try {
            return service.readExecutions(BatchExecutionsFilterParamMapper.toFilter(filter));
        } catch (final InvalidBatchRequestException e) {
            throw BatchErrors.badRequest(e);
        }
    }

    @Override
    public BatchExecutionDetailsDTO readExecution(final long executionId) {
        try {
            return service.readExecution(executionId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<BatchScheduleDTO> readSchedules(final String jobName, final Boolean enabled) {
        return service.readSchedules(BatchSchedulesFilterDTO.builder()
                .jobName(jobName)
                .enabled(enabled)
                .build());
    }

    @Override
    public BatchScheduleNextExecutionsDTO readNextExecutions(final String cronExpression,
            final String timeZone, final int count) {
        try {
            return service.readNextExecutions(cronExpression, timeZone, count);
        } catch (final InvalidBatchRequestException e) {
            throw BatchErrors.badRequest(e);
        }
    }

    @Override
    public BatchScheduleDTO readSchedule(final UUID id) {
        try {
            return service.readSchedule(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }
}
