package com.cycrilabs.vuestra.batch.processing.core.executions.boundary;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import io.quarkus.hibernate.orm.PersistenceUnit;

import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchExecution;

/**
 * Origins of executions and the parts of JBeret's job repository the batch management needs
 * beyond the {@code JobOperator}. Native queries use {@code {h-schema}}, the default schema of the
 * persistence unit.
 */
@ApplicationScoped
public class BatchExecutionsRepository {
    private static final String RUNNING_STATUSES = "('STARTING', 'STARTED', 'STOPPING')";

    @Inject
    @PersistenceUnit("batch-processing")
    EntityManager entityManager;

    public void persist(final BatchExecution entity) {
        entityManager.persist(entity);
    }

    public Optional<BatchExecution> find(final long executionId) {
        return Optional.ofNullable(entityManager.find(BatchExecution.class, executionId));
    }

    /**
     * Serializes the starts of a job across all instances of the application until the end of
     * the current transaction.
     */
    public void lockJob(final String jobName) {
        entityManager.createNativeQuery("SELECT pg_advisory_xact_lock(hashtext(:jobName))")
                .setParameter("jobName", "batch-job:" + jobName)
                .getResultList();
    }

    /**
     * Ids of the running executions of a job, newest first. Reads the database instead of the
     * {@code JobOperator}, so executions of other instances count as well.
     */
    @SuppressWarnings("unchecked")
    public List<Long> findRunningExecutionIds(final String jobName) {
        final List<Number> ids = entityManager.createNativeQuery("""
                        SELECT e.jobexecutionid FROM {h-schema}job_execution e
                        JOIN {h-schema}job_instance i ON i.jobinstanceid = e.jobinstanceid
                        WHERE i.jobname = :jobName AND e.batchstatus IN %s
                        ORDER BY e.jobexecutionid DESC""".formatted(RUNNING_STATUSES))
                .setParameter("jobName", jobName)
                .getResultList();
        return ids.stream().map(Number::longValue).toList();
    }

    /**
     * Ends the executions and steps that are still marked as running, e.g. after the application
     * was stopped during an execution: stopping ones become {@code STOPPED}, all others
     * {@code FAILED}, so they can be restarted.
     *
     * @return the number of executions changed
     */
    public int endInterruptedExecutions() {
        endInterrupted("step_execution");
        return endInterrupted("job_execution");
    }

    private int endInterrupted(final String table) {
        return entityManager.createNativeQuery("""
                        UPDATE {h-schema}%s
                        SET batchstatus = CASE WHEN batchstatus = 'STOPPING' THEN 'STOPPED'
                                               ELSE 'FAILED' END,
                            exitstatus = 'INTERRUPTED',
                            endtime = now()
                        WHERE batchstatus IN %s""".formatted(table, RUNNING_STATUSES))
                .executeUpdate();
    }
}
