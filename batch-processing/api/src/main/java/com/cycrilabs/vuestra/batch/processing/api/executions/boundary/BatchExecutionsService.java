package com.cycrilabs.vuestra.batch.processing.api.executions.boundary;

import java.util.List;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDetailsDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionsFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Starts batch jobs manually and reads the execution history.
 */
public interface BatchExecutionsService {
    /**
     * Checks that the job exists, the parameters are valid and the job may start now.
     *
     * @throws DataNotFoundException if the job is not in the catalog
     * @throws InvalidBatchRequestException if the parameters are invalid or the job is running
     *         and does not allow concurrent executions
     */
    void validateStart(String jobName, StartBatchJobDTO request) throws DataNotFoundException;

    /**
     * Starts the job in the background as the current user; the execution is
     * {@link BatchExecutionSource#MANUAL}.
     *
     * @return the started execution, usually with the status {@code STARTING}
     * @throws DataNotFoundException if the job is not in the catalog
     * @throws InvalidBatchRequestException if the parameters are invalid or the job is running
     *         and does not allow concurrent executions
     */
    BatchExecutionDTO start(String jobName, StartBatchJobDTO request)
            throws DataNotFoundException;

    /**
     * Lists the executions of all jobs, newest first unless sorted otherwise.
     *
     * @throws InvalidBatchRequestException if a sort field is unknown
     */
    ListDTO<BatchExecutionDTO> read(BatchExecutionsFilterDTO filter);

    /**
     * The executions of a job that are starting, running or stopping, newest first; empty if
     * there are none or the job is unknown.
     */
    List<BatchExecutionDTO> readRunning(String jobName);

    /**
     * Reads an execution with its parameters, steps, failure and statistics.
     *
     * @throws DataNotFoundException if there is no such execution
     */
    BatchExecutionDetailsDTO read(long executionId) throws DataNotFoundException;

    /**
     * Checks that the execution exists and is running.
     *
     * @throws DataNotFoundException if there is no such execution
     * @throws InvalidBatchRequestException if it is not running
     */
    void validateStop(long executionId) throws DataNotFoundException;

    /**
     * Requests the stop of a running execution; jobs stop at their next check.
     *
     * @throws DataNotFoundException if there is no such execution
     * @throws InvalidBatchRequestException if it is not running
     */
    void stop(long executionId) throws DataNotFoundException;

    /**
     * Checks that the execution can be restarted.
     *
     * @throws DataNotFoundException if there is no such execution
     * @throws InvalidBatchRequestException if it is not restartable or its job is running
     */
    void validateRestart(long executionId) throws DataNotFoundException;

    /**
     * Restarts a failed or stopped execution with its parameters as a new, manual execution.
     *
     * @return the new execution
     * @throws DataNotFoundException if there is no such execution
     * @throws InvalidBatchRequestException if it is not restartable or its job is running
     */
    BatchExecutionDTO restart(long executionId) throws DataNotFoundException;
}
