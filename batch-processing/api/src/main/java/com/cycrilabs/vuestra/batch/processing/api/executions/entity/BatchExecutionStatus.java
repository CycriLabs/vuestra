package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

/**
 * Status of an execution or step, as in the Jakarta Batch {@code BatchStatus}.
 */
public enum BatchExecutionStatus {
    STARTING,
    STARTED,
    STOPPING,
    STOPPED,
    FAILED,
    COMPLETED,
    ABANDONED;

    /**
     * Whether an execution with this status is still running.
     */
    public boolean isRunning() {
        return this == STARTING || this == STARTED || this == STOPPING;
    }
}
