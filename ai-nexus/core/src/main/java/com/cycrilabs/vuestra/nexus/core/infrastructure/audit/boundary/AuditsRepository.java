package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.boundary;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.Audit;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class AuditsRepository {
    @Inject
    @PersistenceUnit("ai-nexus")
    EntityManager entityManager;

    public void persist(final Audit audit) {
        entityManager.persist(audit);
    }
}
