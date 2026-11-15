package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Execution of a batch job: its origin and its status in the batch runtime.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchExecutionDTO {
    private long executionId;
    private String jobName;
    /**
     * Display name of the job, or its name if the job is no longer in the catalog.
     */
    private String jobDisplayName;
    /**
     * {@code null} for executions started outside of the batch management.
     */
    private BatchExecutionSource source;
    private UUID scheduleId;
    /**
     * Name of the schedule; {@code null} if it was deleted.
     */
    private String scheduleName;
    /**
     * User name of the user who started the execution; {@code null} for scheduled ones.
     */
    private String startedBy;
    private BatchExecutionStatus status;
    private String exitStatus;
    /**
     * When the start was requested.
     */
    private Instant createTime;
    private Instant startTime;
    private Instant endTime;
    /**
     * Time from start to end, or until now while running; {@code null} before the start.
     */
    private Long durationMillis;
}
