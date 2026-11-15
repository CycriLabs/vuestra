package com.cycrilabs.vuestra.batch.processing.core.catalog;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.NoteExpiry;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.notes.api.notes.boundary.NoteExpiryService;

/**
 * Moves the expired scratch notes to the trash through the notes service, by default every 10
 * minutes.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class NoteExpiryJob implements BatchJob {
    static final String DEFAULT_CRON = "0 0/10 * * * ?";

    private final NoteExpiryService service;
    private final CatalogJobSchedules schedules;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(NoteExpiry.JOB_NAME)
                .displayName("Note expiry")
                .description("Moves the expired scratch notes to the trash.")
                .defaultSchedule(schedules.defaultSchedule(NoteExpiry.JOB_NAME,
                        DEFAULT_CRON, "UTC"))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        context.addProcessed(service.expireNotes().getExpired());
    }
}
