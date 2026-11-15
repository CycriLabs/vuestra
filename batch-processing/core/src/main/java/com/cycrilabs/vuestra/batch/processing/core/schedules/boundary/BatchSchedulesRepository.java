package com.cycrilabs.vuestra.batch.processing.core.schedules.boundary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import io.quarkus.hibernate.orm.PersistenceUnit;

import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;

@ApplicationScoped
public class BatchSchedulesRepository {
    @Inject
    @PersistenceUnit("batch-processing")
    EntityManager entityManager;

    public void persist(final BatchSchedule schedule) {
        entityManager.persist(schedule);
    }

    public void remove(final BatchSchedule schedule) {
        entityManager.remove(schedule);
    }

    public Optional<BatchSchedule> find(final UUID id) {
        return Optional.ofNullable(entityManager.find(BatchSchedule.class, id));
    }

    /**
     * Lists the schedules matching the filter, sorted by name.
     */
    public List<BatchSchedule> findByFilter(final BatchSchedulesFilterDTO filter) {
        final List<String> conditions = new ArrayList<>();
        final Map<String, Object> parameters = new HashMap<>();
        if (filter != null && filter.getJobName() != null) {
            conditions.add("s.jobName = :jobName");
            parameters.put("jobName", filter.getJobName());
        }
        if (filter != null && filter.getEnabled() != null) {
            conditions.add("s.enabled = :enabled");
            parameters.put("enabled", filter.getEnabled());
        }
        final String where = conditions.isEmpty()
                             ? ""
                             : " WHERE " + String.join(" AND ", conditions);
        final TypedQuery<BatchSchedule> query = entityManager.createQuery(
                "SELECT s FROM BatchSchedule s" + where + " ORDER BY lower(s.name), s.id",
                BatchSchedule.class);
        parameters.forEach(query::setParameter);
        return query.getResultList();
    }

    /**
     * Serializes the creation of the default schedules across all instances of the application
     * until the end of the current transaction.
     */
    public void lockDefaultSchedules() {
        entityManager.createNativeQuery("SELECT pg_advisory_xact_lock(hashtext(:name))")
                .setParameter("name", "batch-default-schedules")
                .getResultList();
    }

    /**
     * Whether the default schedule of a job was created, even if it was deleted since.
     */
    public boolean hasDefaultSchedule(final String jobName) {
        return !entityManager.createNativeQuery(
                        "SELECT 1 FROM {h-schema}batch_default_schedules WHERE job_name = :jobName")
                .setParameter("jobName", jobName)
                .getResultList()
                .isEmpty();
    }

    public void recordDefaultSchedule(final String jobName, final UUID scheduleId) {
        entityManager.createNativeQuery("""
                        INSERT INTO {h-schema}batch_default_schedules
                            (job_name, schedule_id, created)
                        VALUES (:jobName, :scheduleId, now())""")
                .setParameter("jobName", jobName)
                .setParameter("scheduleId", scheduleId)
                .executeUpdate();
    }

    public List<BatchSchedule> findAll() {
        return findByFilter(null);
    }
}
