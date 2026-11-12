package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Step of an execution with the metrics of the batch runtime; the counts are only meaningful for
 * chunk-oriented steps.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchStepExecutionDTO {
    private long stepExecutionId;
    private String stepName;
    private BatchExecutionStatus status;
    private String exitStatus;
    private Instant startTime;
    private Instant endTime;
    private Long durationMillis;
    private long readCount;
    private long writeCount;
    private long commitCount;
    private long rollbackCount;
    private long readSkipCount;
    private long processSkipCount;
    private long filterCount;
    private long writeSkipCount;
    /**
     * Exception the step failed with, as stored by the batch runtime (truncated stack trace).
     */
    private String failure;
}
