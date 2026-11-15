package com.cycrilabs.vuestra.batch.processing.core.shared.control;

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
}
