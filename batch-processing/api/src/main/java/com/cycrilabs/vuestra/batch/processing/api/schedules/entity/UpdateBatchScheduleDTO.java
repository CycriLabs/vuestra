package com.cycrilabs.vuestra.batch.processing.api.schedules.entity;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Changes a schedule; the job of a schedule cannot change.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateBatchScheduleDTO {
    private String name;
    /**
     * Quartz cron expression, see {@link BatchScheduleDTO#getCronExpression()}.
     */
    private String cronExpression;
    /**
     * IANA time zone the cron expression is evaluated in.
     */
    private String timeZone;
    private boolean enabled;
    /**
     * Values of the parameters that can be set in schedules, by parameter name; missing or blank
     * values get the default of the parameter when the schedule fires.
     */
    private Map<String, String> parameters = new HashMap<>();
}
