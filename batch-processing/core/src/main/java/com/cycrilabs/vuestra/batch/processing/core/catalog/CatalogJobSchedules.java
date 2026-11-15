package com.cycrilabs.vuestra.batch.processing.core.catalog;

import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;

/**
 * Reads the default schedule of a catalog job from {@code vuestra.batch-processing.jobs.<job>.cron}
 * and {@code .time-zone}; {@code off} as cron expression creates the schedule disabled.
 */
final class CatalogJobSchedules {
    private static final String PREFIX = "vuestra.batch-processing.jobs.";

    private CatalogJobSchedules() {
    }

    static BatchJobDefaultSchedule defaultSchedule(final String jobName, final String defaultCron,
            final String defaultTimeZone) {
        final Config config = ConfigProvider.getConfig();
        final String cron = config.getOptionalValue(PREFIX + jobName + ".cron", String.class)
                .orElse(defaultCron);
        final String timeZone = config
                .getOptionalValue(PREFIX + jobName + ".time-zone", String.class)
                .orElse(defaultTimeZone);
        return BatchJobDefaultSchedule.of(cron, defaultCron, timeZone);
    }
}
