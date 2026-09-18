package com.cycrilabs.vuestra.business.identifiers.core.definitions.boundary;

import java.text.MessageFormat;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@ApplicationScoped
public class BusinessIdentifierDefinitionsRepository {
    @Inject
    @PersistenceUnit("business-identifiers")
    EntityManager entityManager;

    public BusinessIdentifierDefinition findByPatternId(final String patternId)
            throws DataNotFoundException {
        final BusinessIdentifierDefinition entity = getSingleResultOrNull(patternId);
        if (entity == null || entity.isDeleted()) {
            final String message = MessageFormat.format(
                    "Business identifier definition with pattern ID \"{0}\" not found.",
                    patternId);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    public BusinessIdentifierDefinition getSingleResultOrNull(final String patternId) {
        try {
            return entityManager.createNamedQuery(BusinessIdentifierDefinition.FIND_BY_PATTERN_ID,
                            BusinessIdentifierDefinition.class)
                    .setParameter(BusinessIdentifierDefinition.COLUMN_PATTERN_ID, patternId)
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    @Transactional
    public void persist(final BusinessIdentifierDefinition entity)
            throws DuplicateEntityKeyException {
        try {
            entityManager.persist(entity);
            entityManager.flush();
        } catch (final PersistenceException e) {
            if (e.getCause() instanceof ConstraintViolationException) {
                final String message = MessageFormat.format(
                        "Business identifier definition with pattern ID \"{0}\" already exists.",
                        entity.getPatternId());
                throw new DuplicateEntityKeyException(message);
            }
            throw e;
        }
    }

    @Transactional
    public void delete(final BusinessIdentifierDefinition entity) {
        entity.setDeleted(true);
        entityManager.merge(entity);
    }
}
