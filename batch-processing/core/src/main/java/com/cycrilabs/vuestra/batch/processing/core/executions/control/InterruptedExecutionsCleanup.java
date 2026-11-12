package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;

import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.shared.control.BatchProcessingConfig;

/**
 * Ends the executions that were interrupted because the application stopped while they ran.
 * Otherwise they would stay running forever and block new starts of their job.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class InterruptedExecutionsCleanup {
    private final BatchExecutionsRepository repository;
    private final BatchProcessingConfig config;

    @Transactional
    void endInterruptedExecutions(@Observes final StartupEvent event) {
        if (!config.endInterruptedExecutionsAtStartup()) {
            return;
        }
        final int count = repository.endInterruptedExecutions();
        if (count > 0) {
            Log.warnf("Ended %d batch executions interrupted by the last shutdown",
                    Integer.valueOf(count));
        }
    }
}
