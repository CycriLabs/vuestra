package com.cycrilabs.vuestra.persons.core.floorplans.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import io.quarkus.hibernate.orm.PersistenceUnit;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.PropertyEntityType;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.PropertyDefinition;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

/**
 * Property definitions of organizations. Writes are skipped in validate only mode.
 */
@RequiredArgsConstructor
@RequestScoped
public class PropertyDefinitionsRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    public void persist(@NotNull final PropertyDefinition entity) {
        entity.setCreator(authenticatedUser.getEmail());
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.persist(entity);
            entityManager.flush();
        }
    }

    public void remove(@NotNull final PropertyDefinition entity) {
        if (!requestExecutionContext.isValidateOnly()) {
            entityManager.remove(entity);
        }
    }

    /**
     * The definitions of the organization for the entity type, ordered by their position.
     */
    @NotNull
    public List<PropertyDefinition> findByOrganization(@NotNull final UUID organizationId,
            @NotNull final PropertyEntityType entityType) {
        return entityManager.createQuery("""
                        SELECT d FROM PropertyDefinition d
                        WHERE d.organization.id = :organizationId AND d.entityType = :entityType
                        ORDER BY d.position, LOWER(d.name), d.id""", PropertyDefinition.class)
                .setParameter("organizationId", organizationId)
                .setParameter("entityType", entityType)
                .getResultList();
    }
}
