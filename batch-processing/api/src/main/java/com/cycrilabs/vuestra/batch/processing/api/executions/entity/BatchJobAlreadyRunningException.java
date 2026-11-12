package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.io.Serial;
import java.text.MessageFormat;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;

/**
 * A job that does not allow concurrent executions is already running.
 */
public class BatchJobAlreadyRunningException extends InvalidBatchRequestException {
    @Serial
    private static final long serialVersionUID = 1L;

    public BatchJobAlreadyRunningException(final String jobName, final long executionId) {
        super(MessageFormat.format("Job \"{0}\" is already running (execution {1}).", jobName,
                String.valueOf(executionId)));
    }
}
