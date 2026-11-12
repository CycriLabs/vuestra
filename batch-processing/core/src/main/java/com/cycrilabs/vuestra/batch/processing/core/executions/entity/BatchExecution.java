package com.cycrilabs.vuestra.batch.processing.core.executions.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;

/**
 * Origin of a JBeret job execution started by the batch management. Everything else about the
 * execution is read from JBeret's job repository, keyed by the same execution id.
 */
@Getter
@Setter
@Entity
@Table(name = "batch_executions")
public class BatchExecution {
    /**
     * Id of the JBeret job execution.
     */
    @Id
    private Long executionId;
    @NotNull
    @Enumerated(EnumType.STRING)
    private BatchExecutionSource source;
    /**
     * Schedule that started the execution, or whose "execute now" started it.
     */
    private UUID scheduleId;
    /**
     * User name of the user who started the execution.
     */
    private String startedBy;
    /**
     * Execution this one restarted.
     */
    private Long restartOf;
    private Instant created;

    @PrePersist
    void prePersist() {
        created = Instant.now();
    }
}
