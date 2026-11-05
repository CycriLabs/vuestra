package com.cycrilabs.vuestra.notifications.core.notifications.boundary;

import java.time.Instant;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.notifications.core.notifications.entity.Notification;
import com.cycrilabs.vuestra.notifications.core.notifications.entity.NotificationStatus;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class NotificationsRepository {
    @Inject
    @PersistenceUnit("notifications")
    EntityManager entityManager;

    public void persist(final Notification entity) {
        entityManager.persist(entity);
    }

    /**
     * Locks the pending notifications that are due, oldest first. Notifications locked by another
     * transaction, e.g. another instance of the application, are skipped, so each notification is
     * sent by one instance only. Native, because JPQL cannot skip locked rows; {@code {h-schema}}
     * is the default schema of the persistence unit, which native queries do not apply.
     *
     * @param limit the maximum number of notifications
     */
    @SuppressWarnings("unchecked")
    public List<Notification> lockDue(final Instant now, final int limit) {
        return entityManager.createNativeQuery("""
                        SELECT * FROM {h-schema}notifications
                        WHERE status = :status AND next_attempt_at <= :now
                        ORDER BY next_attempt_at
                        LIMIT :limit
                        FOR UPDATE SKIP LOCKED""", Notification.class)
                .setParameter("status", NotificationStatus.PENDING.name())
                .setParameter("now", now)
                .setParameter("limit", Integer.valueOf(limit))
                .getResultList();
    }
}
