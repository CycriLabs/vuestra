package com.cycrilabs.vuestra.batch.processing.core.executions.boundary;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import io.quarkus.hibernate.orm.PersistenceUnit;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionStatus;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionsFilterDTO;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchExecution;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.JobExecutionRecord;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.StepExecutionRecord;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;

/**
 * Origins of executions and the parts of JBeret's job repository the batch management needs
 * beyond the {@code JobOperator}. Native queries use {@code {h-schema}}, the default schema of the
 * persistence unit.
 */
@ApplicationScoped
public class BatchExecutionsRepository {
    private static final String RUNNING_STATUSES = "('STARTING', 'STARTED', 'STOPPING')";
    private static final String FROM_EXECUTIONS = " FROM JobExecutionRecord e JOIN e.jobInstance i"
            + " LEFT JOIN BatchExecution o ON o.executionId = e.id"
            + " LEFT JOIN BatchSchedule s ON s.id = o.scheduleId";
    private static final String SELECT_EXECUTIONS = "SELECT e, o, s.name";
    /**
     * Sort fields of the API and the attribute they sort by.
     */
    private static final Map<String, String> SORT_FIELDS = Map.of(
            BatchExecutionsFilterDTO.SORT_EXECUTION_ID, "e.id",
            BatchExecutionsFilterDTO.SORT_JOB_NAME, "i.jobName",
            BatchExecutionsFilterDTO.SORT_STATUS, "e.batchStatus",
            BatchExecutionsFilterDTO.SORT_CREATE_TIME, "e.createTime",
            BatchExecutionsFilterDTO.SORT_START_TIME, "e.startTime",
            BatchExecutionsFilterDTO.SORT_END_TIME, "e.endTime");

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

    /**
     * Lists the executions matching the filter with their origin, if recorded.
     *
     * @throws InvalidBatchRequestException if a sort field is unknown
     */
    public List<ExecutionRow> findByFilter(final BatchExecutionsFilterDTO filter) {
        final Map<String, Object> parameters = new HashMap<>();
        final String where = where(filter, parameters);
        final TypedQuery<Object[]> query = entityManager.createQuery(
                SELECT_EXECUTIONS + FROM_EXECUTIONS + where + orderBy(filter), Object[].class);
        parameters.forEach(query::setParameter);
        query.setFirstResult(filter.getSkip().intValue());
        if (filter.getTop().intValue() > 0) {
            query.setMaxResults(filter.getTop().intValue());
        }
        return query.getResultList().stream().map(ExecutionRow::of).toList();
    }

    public long countByFilter(final BatchExecutionsFilterDTO filter) {
        final Map<String, Object> parameters = new HashMap<>();
        final TypedQuery<Long> query = entityManager.createQuery(
                "SELECT count(e)" + FROM_EXECUTIONS + where(filter, parameters), Long.class);
        parameters.forEach(query::setParameter);
        return query.getSingleResult().longValue();
    }

    public Optional<ExecutionRow> findExecution(final long executionId) {
        return entityManager.createQuery(SELECT_EXECUTIONS + FROM_EXECUTIONS
                        + " WHERE e.id = :id", Object[].class)
                .setParameter("id", Long.valueOf(executionId))
                .getResultStream()
                .findFirst()
                .map(ExecutionRow::of);
    }

    /**
     * The newest execution of each job, by job name.
     */
    public Map<String, ExecutionRow> findLastExecutionPerJob() {
        final Map<String, ExecutionRow> result = new HashMap<>();
        entityManager.createQuery(SELECT_EXECUTIONS + FROM_EXECUTIONS
                        + " WHERE e.id IN (SELECT max(e2.id) FROM JobExecutionRecord e2"
                        + " GROUP BY e2.jobInstance.jobName)", Object[].class)
                .getResultStream()
                .map(ExecutionRow::of)
                .forEach(row -> result.put(row.execution().getJobInstance().getJobName(), row));
        return result;
    }

    /**
     * The newest execution started by each schedule, by schedule id.
     */
    public Map<UUID, ExecutionRow> findLastExecutionPerSchedule() {
        final Map<UUID, ExecutionRow> result = new HashMap<>();
        entityManager.createQuery(SELECT_EXECUTIONS + FROM_EXECUTIONS
                        + " WHERE e.id IN (SELECT max(o2.executionId) FROM BatchExecution o2"
                        + " WHERE o2.scheduleId IS NOT NULL GROUP BY o2.scheduleId)",
                        Object[].class)
                .getResultStream()
                .map(ExecutionRow::of)
                .forEach(row -> result.put(row.origin().getScheduleId(), row));
        return result;
    }

    /**
     * The newest execution started by a schedule.
     */
    public Optional<ExecutionRow> findLastExecutionOfSchedule(final UUID scheduleId) {
        return entityManager.createQuery(SELECT_EXECUTIONS + FROM_EXECUTIONS
                        + " WHERE o.scheduleId = :scheduleId ORDER BY e.id DESC", Object[].class)
                .setParameter("scheduleId", scheduleId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .map(ExecutionRow::of);
    }

    public List<StepExecutionRecord> findSteps(final long executionId) {
        return entityManager.createQuery("""
                        SELECT s FROM StepExecutionRecord s WHERE s.jobExecutionId = :id
                        ORDER BY s.id""", StepExecutionRecord.class)
                .setParameter("id", Long.valueOf(executionId))
                .getResultList();
    }

    /**
     * Whether the execution is the newest one of its job instance; only those can be restarted.
     */
    public boolean isNewestOfInstance(final JobExecutionRecord execution) {
        final Long newest = entityManager.createQuery("""
                        SELECT max(e.id) FROM JobExecutionRecord e
                        WHERE e.jobInstance = :instance""", Long.class)
                .setParameter("instance", execution.getJobInstance())
                .getSingleResult();
        return Objects.equals(newest, execution.getId());
    }

    /**
     * The status of a JBeret status column; not yet set while the execution is created.
     */
    public static BatchExecutionStatus status(final String batchStatus) {
        return batchStatus == null
               ? BatchExecutionStatus.STARTING
               : BatchExecutionStatus.valueOf(batchStatus);
    }

    private static String where(final BatchExecutionsFilterDTO filter,
            final Map<String, Object> parameters) {
        final List<String> conditions = new ArrayList<>();
        if (filter.getJobName() != null) {
            conditions.add("i.jobName = :jobName");
            parameters.put("jobName", filter.getJobName());
        }
        if (filter.getStatus() != null) {
            conditions.add("e.batchStatus = :status");
            parameters.put("status", filter.getStatus().name());
        }
        if (filter.getSource() != null) {
            conditions.add("o.source = :source");
            parameters.put("source", filter.getSource());
        }
        if (filter.getScheduleId() != null) {
            conditions.add("o.scheduleId = :scheduleId");
            parameters.put("scheduleId", filter.getScheduleId());
        }
        if (filter.getCreatedFrom() != null) {
            conditions.add("e.createTime >= :createdFrom");
            parameters.put("createdFrom", filter.getCreatedFrom());
        }
        if (filter.getCreatedTo() != null) {
            conditions.add("e.createTime < :createdTo");
            parameters.put("createdTo", filter.getCreatedTo());
        }
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    /**
     * Sorts by the requested fields, then newest first, so that pages are stable.
     */
    private static String orderBy(final BatchExecutionsFilterDTO filter) {
        final List<String> orders = new ArrayList<>();
        if (filter.getSort() != null) {
            for (final SortRequestDTO sort : filter.getSort()) {
                final String attribute = SORT_FIELDS.get(sort.getField());
                if (attribute == null) {
                    throw new InvalidBatchRequestException(MessageFormat.format(
                            "Executions cannot be sorted by \"{0}\".", sort.getField()));
                }
                orders.add(attribute + (sort.isAscending() ? " ASC" : " DESC NULLS LAST"));
            }
        }
        orders.add("e.id DESC");
        return " ORDER BY " + String.join(", ", orders);
    }

    /**
     * A job execution with its origin, {@code null} if it was not started by the batch
     * management, and the name of its schedule, {@code null} if it has none or it was deleted.
     */
    public record ExecutionRow(JobExecutionRecord execution, BatchExecution origin,
                               String scheduleName) {
        static ExecutionRow of(final Object[] row) {
            return new ExecutionRow((JobExecutionRecord) row[0], (BatchExecution) row[1],
                    (String) row[2]);
        }

        public BatchExecutionStatus status() {
            return BatchExecutionsRepository.status(execution.getBatchStatus());
        }
    }
}
