package com.cycrilabs.vuestra.business.identifiers.core.identifiers.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.core.definitions.boundary.BusinessIdentifierDefinitionsRepository;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity.BusinessIdentifier;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity_;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifiersRepository {
    private final BusinessIdentifierDefinitionsRepository repository;

    @Inject
    @PersistenceUnit("business-identifiers")
    EntityManager entityManager;

    @Transactional
    public BusinessIdentifier create(final String patternId)
            throws DataNotFoundException, DuplicateEntityKeyException {
        final BusinessIdentifierDefinition businessIdentifierDefinition =
                repository.findByPatternId(patternId);
        return findOrCreate(businessIdentifierDefinition);
    }

    public BusinessIdentifier findOrCreate(
            final BusinessIdentifierDefinition businessIdentifierDefinition)
            throws DuplicateEntityKeyException {
        final BusinessIdentifier businessIdentifier =
                findById(businessIdentifierDefinition.getId());
        if (businessIdentifier != null) {
            return businessIdentifier;
        }

        final BusinessIdentifier newBusinessIdentifier = new BusinessIdentifier();
        newBusinessIdentifier.setCreator(businessIdentifierDefinition.getCreator());
        newBusinessIdentifier.setLast(businessIdentifierDefinition.getStart());
        newBusinessIdentifier.setBusinessIdentifierDefinition(businessIdentifierDefinition);
        persist(newBusinessIdentifier);
        return newBusinessIdentifier;
    }

    public BusinessIdentifier read(final String patternId) throws DataNotFoundException {
        final BusinessIdentifierDefinition businessIdentifierDefinition =
                repository.findByPatternId(patternId);
        return findById(businessIdentifierDefinition.getId());
    }

    public BusinessIdentifier findById(final UUID id) {
        try {
            return entityManager.createNamedQuery(BusinessIdentifier.FIND_BY_ID,
                            BusinessIdentifier.class)
                    .setParameter(BaseEntity_.ID, id)
                    .getSingleResult();
        } catch (final NoResultException e) {
            return null;
        }
    }

    @Transactional
    public void updateNumber(final BusinessIdentifier businessIdentifier, final double number) {
        businessIdentifier.setLast(number);
        entityManager.merge(businessIdentifier);
    }

    public void persist(final BusinessIdentifier entity) throws DuplicateEntityKeyException {
        try {
            entityManager.persist(entity);
        } catch (final ConstraintViolationException e) {
            throw new DuplicateEntityKeyException(e.getMessage());
        }
    }
}
