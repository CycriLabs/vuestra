package com.cycrilabs.vuestra.notes.core.notes.job;

import java.time.LocalDateTime;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;

import io.quarkus.hibernate.orm.PersistenceUnit;
import io.quarkus.logging.Log;

/**
 * Batch job that moves expired scratch notes to the trash, by default every 10 minutes. Runs
 * without a user context, so it works on the persistence unit directly instead of using the
 * user-aware repositories.
 */
@ApplicationScoped
public class NoteExpiryJob implements BatchJob {
    public static final String JOB_NAME = "note-expiry";
    private static final String DEFAULT_CRON = "0 0/10 * * * ?";

    @Inject
    @PersistenceUnit("notes")
    EntityManager entityManager;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(JOB_NAME)
                .displayName("Note expiry")
                .description("Moves the expired scratch notes to the trash.")
                .defaultSchedule(BatchJobDefaultSchedule.builder()
                        .cronExpression(DEFAULT_CRON)
                        .timeZone("UTC")
                        .enabled(true)
                        .build())
                .build();
    }

    @Override
    @Transactional
    public void execute(final BatchJobContext context) {
        final LocalDateTime now = LocalDateTime.now();
        final int expired = entityManager.createQuery("""
                        UPDATE Note n SET n.status = :deleted, n.updated = :now
                        WHERE n.status = :active AND n.expiresAt < :now
                        """)
                .setParameter("deleted", NoteStatus.DELETED)
                .setParameter("active", NoteStatus.ACTIVE)
                .setParameter("now", now)
                .executeUpdate();
        context.addProcessed(expired);
        if (expired > 0) {
            Log.infof("Moved %d expired note(s) to the trash", Integer.valueOf(expired));
        }
    }
}
