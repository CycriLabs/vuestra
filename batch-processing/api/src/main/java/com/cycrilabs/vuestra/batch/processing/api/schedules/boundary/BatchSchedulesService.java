package com.cycrilabs.vuestra.batch.processing.api.schedules.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleNextExecutionsDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Manages the schedules of the batch jobs. The schedules are the source of truth; their Quartz
 * triggers are kept in sync with them.
 */
public interface BatchSchedulesService {
    /**
     * Lists the schedules, sorted by name.
     */
    ListDTO<BatchScheduleDTO> read(BatchSchedulesFilterDTO filter);

    /**
     * @throws DataNotFoundException if there is no such schedule
     */
    BatchScheduleDTO read(UUID id) throws DataNotFoundException;

    /**
     * Computes the next times a cron expression fires.
     *
     * @param count how many times, 1 to 10
     * @throws InvalidBatchRequestException if the cron expression, the time zone or the count is
     *         invalid
     */
    BatchScheduleNextExecutionsDTO nextExecutions(String cronExpression, String timeZone,
            int count);

    /**
     * @throws InvalidBatchRequestException if the schedule is invalid; the details name the
     *         fields
     */
    void validateCreate(CreateBatchScheduleDTO request);

    /**
     * @throws InvalidBatchRequestException if the schedule is invalid
     */
    BatchScheduleDTO create(CreateBatchScheduleDTO request);

    /**
     * @throws DataNotFoundException if there is no such schedule
     * @throws InvalidBatchRequestException if the schedule is invalid
     */
    void validateUpdate(UUID id, UpdateBatchScheduleDTO request) throws DataNotFoundException;

    /**
     * @throws DataNotFoundException if there is no such schedule
     * @throws InvalidBatchRequestException if the schedule is invalid
     */
    BatchScheduleDTO update(UUID id, UpdateBatchScheduleDTO request)
            throws DataNotFoundException;

    /**
     * Checks that the schedule exists.
     *
     * @throws DataNotFoundException if there is no such schedule
     */
    void validateExists(UUID id) throws DataNotFoundException;

    /**
     * Deletes the schedule; its executions stay in the history.
     *
     * @throws DataNotFoundException if there is no such schedule
     */
    void delete(UUID id) throws DataNotFoundException;

    /**
     * Enables or disables the schedule.
     *
     * @throws DataNotFoundException if there is no such schedule
     */
    BatchScheduleDTO setEnabled(UUID id, boolean enabled) throws DataNotFoundException;

    /**
     * Checks that the schedule's job exists, its parameters are still valid and the job may
     * start now.
     *
     * @throws DataNotFoundException if there is no such schedule
     * @throws InvalidBatchRequestException if the schedule cannot start its job
     */
    void validateExecute(UUID id) throws DataNotFoundException;

    /**
     * Starts the schedule's job now with its parameters as the current user; the execution is
     * {@link BatchExecutionSource#MANUAL} and refers to the schedule. Also works for disabled
     * schedules.
     *
     * @throws DataNotFoundException if there is no such schedule
     * @throws InvalidBatchRequestException if the schedule cannot start its job
     */
    BatchExecutionDTO execute(UUID id) throws DataNotFoundException;
}
