package com.cycrilabs.vuestra.batch.processing.api.schedules.entity;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;

/**
 * Schedule that starts a batch job with its own parameters whenever its cron expression fires.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchScheduleDTO {
    private UUID id;
    private String name;
    private String jobName;
    /**
     * Display name of the job, or its name if the job is no longer in the catalog.
     */
    private String jobDisplayName;
    /**
     * Quartz cron expression: seconds, minutes, hours, day of month, month, day of week and an
     * optional year.
     */
    private String cronExpression;
    /**
     * IANA time zone the cron expression is evaluated in, e.g. {@code Europe/Berlin}.
     */
    private String timeZone;
    private boolean enabled;
    /**
     * Values of the parameters that can be set in schedules, by parameter key, typed like
     * property values; parameters without a value get their default when the schedule fires.
     */
    private Map<String, Object> parameters = new HashMap<>();
    /**
     * Next time the schedule fires; {@code null} if it is disabled or never fires again.
     */
    private Instant nextExecutionAt;
    /**
     * Newest execution started by the schedule, also by "execute now".
     */
    private BatchExecutionDTO lastExecution;
    private LocalDateTime created;
    private LocalDateTime updated;
}
