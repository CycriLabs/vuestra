package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

/**
 * Filters the execution history; all given filters must match.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class BatchExecutionsFilterDTO extends PageRequestDTO {
    /**
     * Fields the executions can be sorted by. Without a sort, the newest executions come first.
     */
    public static final String SORT_EXECUTION_ID = "executionId";
    public static final String SORT_JOB_NAME = "jobName";
    public static final String SORT_STATUS = "status";
    public static final String SORT_CREATE_TIME = "createTime";
    public static final String SORT_START_TIME = "startTime";
    public static final String SORT_END_TIME = "endTime";

    private String jobName;
    private BatchExecutionStatus status;
    private BatchExecutionSource source;
    private UUID scheduleId;
    /**
     * Only executions requested at or after this time.
     */
    private Instant createdFrom;
    /**
     * Only executions requested before this time.
     */
    private Instant createdTo;
}
