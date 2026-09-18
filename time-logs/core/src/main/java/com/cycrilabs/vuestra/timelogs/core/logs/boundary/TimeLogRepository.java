package com.cycrilabs.vuestra.timelogs.core.logs.boundary;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;
import com.cycrilabs.vuestra.timelogs.core.logs.entity.TimeLog;
import com.cycrilabs.vuestra.timelogs.core.logs.entity.TimeLog_;

import io.quarkus.hibernate.orm.PersistenceUnit;

/**
 * Repository for TimeLog entity operations.
 */
@RequestScoped
public class TimeLogRepository {
    @Inject
    @PersistenceUnit("time-logs")
    EntityManager entityManager;

    /**
     * Persist a time log entity.
     *
     * @param timeLog the time log to persist
     */
    public void persist(final TimeLog timeLog) {
        entityManager.persist(timeLog);
    }

    /**
     * Find a time log by ID.
     *
     * @param id the time log ID
     * @return the time log if found, null otherwise
     */
    public TimeLog findById(final UUID id) {
        return entityManager.find(TimeLog.class, id);
    }

    /**
     * Delete a time log by ID.
     *
     * @param id the time log ID
     * @return true if deleted, false if not found
     */
    public boolean deleteById(final UUID id) {
        final TimeLog timeLog = findById(id);
        if (timeLog == null) {
            return false;
        }
        entityManager.remove(timeLog);
        return true;
    }

    /**
     * Find time logs with any combination of filters using criteria queries.
     * This method efficiently handles all filter combinations.
     *
     * @param queryParams filter parameters
     * @return list of time logs
     */
    public List<TimeLog> findByFilters(final TimeLogRequestDTO queryParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<TimeLog> cq = cb.createQuery(TimeLog.class);
        final Root<TimeLog> root = cq.from(TimeLog.class);

        final List<Predicate> predicates = new ArrayList<>();

        if (queryParams.getUserId() != null) {
            predicates.add(cb.equal(root.get(TimeLog_.USER_ID), queryParams.getUserId()));
        }

        if (queryParams.getBusinessIdentifier() != null) {
            predicates.add(
                    cb.equal(root.get(TimeLog_.BUSINESS_IDENTIFIER),
                            queryParams.getBusinessIdentifier()));
        }

        if (queryParams.getBusinessType() != null) {
            predicates.add(
                    cb.equal(root.get(TimeLog_.BUSINESS_TYPE), queryParams.getBusinessType()));
        }

        if (queryParams.getBusinessModule() != null) {
            predicates.add(
                    cb.equal(root.get(TimeLog_.BUSINESS_MODULE), queryParams.getBusinessModule()));
        }

        if (queryParams.getStartTime() != null) {
            predicates.add(
                    cb.greaterThanOrEqualTo(root.get(TimeLog_.START_TIME),
                            queryParams.getStartTime()));
        }

        if (queryParams.getEndTime() != null) {
            predicates.add(
                    cb.lessThanOrEqualTo(root.get(TimeLog_.END_TIME), queryParams.getEndTime()));
        }

        cq.where(predicates.toArray(Predicate[]::new));

        final TypedQuery<TimeLog> query = entityManager.createQuery(cq);
        return query.getResultList();
    }
}
