package com.cycrilabs.vuestra.business.identifiers.core.identifiers.boundary;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.business.identifiers.core.definitions.boundary.BusinessIdentifierDefinitionsRepository;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;
import com.cycrilabs.vuestra.business.identifiers.core.identifiers.entity.BusinessIdentifier;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity_;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class BusinessIdentifiersRepository {
    private final BusinessIdentifierDefinitionsRepository repository;

    @Inject
    @PersistenceUnit("business-identifiers")
    EntityManager entityManager;

    /**
     * Hands out the next number of the definition: {@code start} for the first identifier and
     * whenever the period changes, otherwise the last number plus {@code step}.
     *
     * <p>The counter is created and incremented by single statements, so concurrent callers get
     * distinct numbers: the update locks the row until the transaction ends, a concurrent caller
     * waits and then increments the committed number.
     *
     * @param period
     *         the date parts of the identifier to create
     * @param issued
     *         the creation date of the identifier
     */
    @Transactional
    public long next(final BusinessIdentifierDefinition definition, final String period,
            final LocalDate issued) {
        final LocalDateTime now = LocalDateTime.now();
        // starts one step before the start, so the update below hands out the start
        entityManager.createNativeQuery("""
                        INSERT INTO {h-schema}business_identifier
                            (business_identifier_definition_id, creator, created, updated,
                             last, period)
                        VALUES (:id, :creator, :now, :now, :initial, :period)
                        ON CONFLICT (business_identifier_definition_id) DO NOTHING""")
                .setParameter("id", definition.getId())
                .setParameter("creator", definition.getCreator())
                .setParameter("now", now)
                .setParameter("initial", definition.getStart() - definition.getStep())
                .setParameter("period", period)
                .executeUpdate();

        final Object number = entityManager.createNativeQuery("""
                        UPDATE {h-schema}business_identifier
                        SET last    = CASE WHEN period = :period THEN last + :step ELSE :start END,
                            period  = :period,
                            issued  = :issued,
                            updated = :now
                        WHERE business_identifier_definition_id = :id
                        RETURNING last""")
                .setParameter("id", definition.getId())
                .setParameter("period", period)
                .setParameter("step", definition.getStep())
                .setParameter("start", definition.getStart())
                .setParameter("issued", issued)
                .setParameter("now", now)
                .getSingleResult();
        return ((Number) number).longValue();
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
}
