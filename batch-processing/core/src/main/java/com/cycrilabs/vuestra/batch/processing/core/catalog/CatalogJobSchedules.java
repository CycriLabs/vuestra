package com.cycrilabs.vuestra.batch.processing.core.catalog;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.shared.control.BatchProcessingConfig;

/**
 * The default schedules of the catalog jobs, configurable with
 * {@code vuestra.batch-processing.jobs.<job>.cron} and {@code .time-zone}; {@code off} as cron
 * expression creates the schedule disabled.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class CatalogJobSchedules {
    private final BatchProcessingConfig config;

    BatchJobDefaultSchedule defaultSchedule(final String jobName, final String defaultCron,
            final String defaultTimeZone) {
        final Optional<BatchProcessingConfig.Job> job =
                Optional.ofNullable(config.jobs().get(jobName));
        return BatchJobDefaultSchedule.of(
                job.flatMap(BatchProcessingConfig.Job::cron).orElse(defaultCron), defaultCron,
                job.flatMap(BatchProcessingConfig.Job::timeZone).orElse(defaultTimeZone));
    }
}
