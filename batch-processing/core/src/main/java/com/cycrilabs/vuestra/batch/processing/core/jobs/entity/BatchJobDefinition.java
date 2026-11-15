package com.cycrilabs.vuestra.batch.processing.core.jobs.entity;

import java.util.List;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;

import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;

/**
 * Describes a batch job of the catalog: its name, texts, parameters, concurrency policy and
 * default schedule.
 */
@Value
@Builder
public class BatchJobDefinition {
    /**
     * Unique technical name of the job in kebab case, e.g. {@code exchange-rate-sync}. Executions
     * in the history keep it, so it must not change.
     */
    @NonNull
    String jobName;
    @NonNull
    String displayName;
    String description;
    @Singular
    /**
     * Parameters in the order they are shown; their positions are set when the job is
     * registered.
     */
    List<BatchJobParameterDTO> parameters;
    /**
     * Whether executions of the job may run at the same time, also when started by different
     * schedules. Off by default: a start is rejected while an execution of the job is running.
     */
    boolean concurrentExecutionAllowed;
    /**
     * Schedule created for the job once, when it is first registered; {@code null} for none.
     * Afterwards the schedules are managed by the users only, also if they delete it.
     */
    BatchJobDefaultSchedule defaultSchedule;
}
