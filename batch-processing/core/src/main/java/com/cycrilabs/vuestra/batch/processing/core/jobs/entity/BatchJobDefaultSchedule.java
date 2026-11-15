package com.cycrilabs.vuestra.batch.processing.core.jobs.entity;

import java.util.Locale;
import java.util.Set;

import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

/**
 * Schedule a job gets when it is first registered, with the defaults of all parameters.
 */
@Value
@Builder
public class BatchJobDefaultSchedule {
    /**
     * Values of a configured cron expression that disable a schedule, as for {@code @Scheduled}.
     */
    private static final Set<String> DISABLED = Set.of("off", "disabled");

    /**
     * Quartz cron expression.
     */
    @NonNull
    String cronExpression;
    /**
     * IANA time zone of the cron expression.
     */
    @NonNull
    String timeZone;
    boolean enabled;

    /**
     * The default schedule of a configured cron expression and time zone; {@code off} or
     * {@code disabled} as cron expression create a disabled schedule with the fallback.
     *
     * @param configuredCron the configured cron expression
     * @param fallbackCron the cron expression of a disabled schedule
     */
    public static BatchJobDefaultSchedule of(final String configuredCron,
            final String fallbackCron, final String timeZone) {
        final boolean disabled = DISABLED.contains(configuredCron.strip().toLowerCase(Locale.ROOT));
        return BatchJobDefaultSchedule.builder()
                .cronExpression(disabled ? fallbackCron : configuredCron.strip())
                .timeZone(timeZone.strip())
                .enabled(!disabled)
                .build();
    }
}
