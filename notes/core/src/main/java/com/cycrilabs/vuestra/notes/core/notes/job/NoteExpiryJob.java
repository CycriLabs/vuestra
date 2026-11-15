package com.cycrilabs.vuestra.notes.core.notes.job;

import java.time.LocalDateTime;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;

import io.quarkus.hibernate.orm.PersistenceUnit;
import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;

/**
 * Moves expired scratch notes to the trash. Runs without a user context, so it works on the
 * persistence unit directly instead of using the user-aware repositories.
 */
@ApplicationScoped
public class NoteExpiryJob {
    @Inject
    @PersistenceUnit("notes")
    EntityManager entityManager;

    @Transactional
    @Scheduled(every = "10m", delayed = "1m",
            concurrentExecution = Scheduled.ConcurrentExecution.SKIP,
            executeWith = Scheduled.SIMPLE)
    void expireNotes() {
        final LocalDateTime now = LocalDateTime.now();
        final int expired = entityManager.createQuery("""
                        UPDATE Note n SET n.status = :deleted, n.updated = :now
                        WHERE n.status = :active AND n.expiresAt < :now
                        """)
                .setParameter("deleted", NoteStatus.DELETED)
                .setParameter("active", NoteStatus.ACTIVE)
                .setParameter("now", now)
                .executeUpdate();
        if (expired > 0) {
            Log.infof("Moved %d expired note(s) to the trash", Integer.valueOf(expired));
        }
    }
}
