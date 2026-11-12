package com.cycrilabs.vuestra.batch.processing.api.executions.entity;

/**
 * What started an execution.
 */
public enum BatchExecutionSource {
    /**
     * A user, through the start command, a restart or "execute schedule now".
     */
    MANUAL,
    /**
     * A schedule at one of its fire times.
     */
    SCHEDULED
}
