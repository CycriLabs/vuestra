package com.cycrilabs.vuestra.notifications.core.preferences.boundary;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationType;
import com.cycrilabs.vuestra.notifications.core.preferences.entity.NotificationPreference;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class NotificationPreferencesRepository {
    @Inject
    @PersistenceUnit("notifications")
    EntityManager entityManager;

    public void persist(final NotificationPreference entity) {
        entityManager.persist(entity);
    }

    public List<NotificationPreference> findByPerson(final UUID personId) {
        return entityManager.createNamedQuery(NotificationPreference.FIND_BY_PERSON,
                        NotificationPreference.class)
                .setParameter("personId", personId)
                .getResultList();
    }

    /**
     * The channels through which the person does not want to receive the type.
     */
    public Set<String> findDisabledChannels(final UUID personId, final NotificationType type) {
        return new HashSet<>(entityManager.createNamedQuery(
                        NotificationPreference.FIND_DISABLED_CHANNELS, String.class)
                .setParameter("personId", personId)
                .setParameter("type", type)
                .getResultList());
    }
}
