package com.cycrilabs.vuestra.batch.processing.client.rest.executions.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionStatus;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

/**
 * Query parameters of the execution history; all given filters must match. The times are ISO 8601
 * instants, e.g. {@code 2026-11-12T00:00:00Z}. Sortable with {@code $sort} by
 * {@code executionId}, {@code jobName}, {@code status}, {@code createTime}, {@code startTime} and
 * {@code endTime}; without a sort, the newest executions come first.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class BatchExecutionsFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("jobName")
    private String jobName;
    @QueryParam("status")
    private BatchExecutionStatus status;
    @QueryParam("source")
    private BatchExecutionSource source;
    @QueryParam("scheduleId")
    private UUID scheduleId;
    /**
     * Only executions requested at or after this time.
     */
    @QueryParam("createdFrom")
    private Instant createdFrom;
    /**
     * Only executions requested before this time.
     */
    @QueryParam("createdTo")
    private Instant createdTo;
}
