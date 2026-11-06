package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class DeskBookingSettingsRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    public Optional<DeskBookingSettings> findByOrganizationId(
            @NotNull final UUID organizationId) {
        return entityManager.createQuery("SELECT s FROM DeskBookingSettings s "
                                + "WHERE s.organization.id = :organizationId",
                        DeskBookingSettings.class)
                .setParameter("organizationId", organizationId)
                .getResultStream()
                .findFirst();
    }

    /**
     * Stores new settings, or flushes the changes of stored ones.
     */
    @Transactional
    public void save(@NotNull final DeskBookingSettings entity) {
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }
        if (entity.getId() == null) {
            entity.setCreator(authenticatedUser.getCreator());
            entityManager.persist(entity);
        }
        entityManager.flush();
    }
}
