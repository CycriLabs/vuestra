package com.cycrilabs.vuestra.nexus.core.infrastructure.audit.control;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.boundary.AuditsRepository;
import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.Audit;
import com.cycrilabs.vuestra.nexus.core.infrastructure.audit.entity.AuditDTO;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class AuditsController {
    private final AuditMapper mapper;
    private final AuthenticatedUser authenticatedUser;
    private final AuditsRepository auditsRepository;

    public void store(final AuditDTO audit) {
        final Audit entity = mapper.fromDTO(audit);
        entity.setCreator(authenticatedUser.getEmail());

        auditsRepository.persist(entity);
    }
}
