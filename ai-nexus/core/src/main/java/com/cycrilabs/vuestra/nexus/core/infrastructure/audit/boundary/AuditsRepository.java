package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.boundary;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.Audit;

@RequiredArgsConstructor
@ApplicationScoped
public class AuditsRepository {
    private final EntityManager entityManager;

    public void persist(final Audit audit) {
        entityManager.persist(audit);
    }
}
