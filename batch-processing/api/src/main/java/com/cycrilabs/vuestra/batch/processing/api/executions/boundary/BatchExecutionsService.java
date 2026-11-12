package com.cycrilabs.vuestra.batch.processing.api.executions.boundary;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.StartBatchJobDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Starts batch jobs manually.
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
}
