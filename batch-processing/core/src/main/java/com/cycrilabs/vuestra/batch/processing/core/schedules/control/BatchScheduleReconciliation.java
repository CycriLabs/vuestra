package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import io.quarkus.runtime.StartupEvent;

import com.cycrilabs.vuestra.batch.processing.core.schedules.boundary.BatchSchedulesRepository;

/**
 * Makes the Quartz triggers match the schedules at startup, e.g. after the triggers were changed
 * or removed outside of the batch management.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchScheduleReconciliation {
    private final BatchSchedulesRepository repository;
    private final BatchScheduleTriggers triggers;

    @Transactional
    void reconcile(@Observes final StartupEvent event) {
        triggers.reconcile(repository.findAll());
    }
}
