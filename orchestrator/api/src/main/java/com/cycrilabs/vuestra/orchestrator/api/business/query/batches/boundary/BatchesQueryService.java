package com.cycrilabs.vuestra.orchestrator.api.business.query.batches.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionsFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleNextExecutionsDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface BatchesQueryService {
    ListDTO<BatchJobDTO> readJobs();

    BatchJobDTO readJob(final String jobName) throws DataNotFoundException;

    ListDTO<BatchExecutionDTO> readExecutions(final BatchExecutionsFilterDTO filter);

    BatchExecutionDetailsDTO readExecution(final long executionId) throws DataNotFoundException;

    ListDTO<BatchScheduleDTO> readSchedules(BatchSchedulesFilterDTO filter);

    BatchScheduleDTO readSchedule(UUID id) throws DataNotFoundException;

    BatchScheduleNextExecutionsDTO readNextExecutions(String cronExpression, String timeZone,
            int count);
}
