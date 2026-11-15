package com.cycrilabs.vuestra.batch.processing.core.shared.control;

import java.util.Map;
import java.util.Optional;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Configuration of the batch management.
 */
@ConfigMapping(prefix = "vuestra.batch-processing")
public interface BatchProcessingConfig {
    /**
     * Whether executions still marked as running are ended at startup, because the application
     * stopped while they ran. Only correct as long as the application runs as a single instance:
     * with several instances, an instance would end the executions of the others.
     */
    @WithDefault("true")
    boolean endInterruptedExecutionsAtStartup();

    /**
     * Settings of the jobs of the catalog by job name, e.g. {@code security-price-sync}.
     */
    Map<String, Job> jobs();

    interface Job {
        /**
         * Quartz cron expression of the default schedule, created once at the first start of the
         * job; {@code off} creates it disabled. Defaults to the cron expression of the job.
         */
        Optional<String> cron();

        /**
         * IANA time zone of the {@link #cron()} expression. Defaults to the time zone of the job.
         */
        Optional<String> timeZone();
    }
}
