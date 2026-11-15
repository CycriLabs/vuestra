package com.cycrilabs.vuestra.batch.processing.core.executions.control;

import java.util.function.BooleanSupplier;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.executions.entity.BatchJobStatistics;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobParameters;

/**
 * Context of a running execution, created by the {@link BatchJobBatchlet}.
 */
public class DefaultBatchJobContext implements BatchJobContext {
    private final long executionId;
    private final BatchJobParameters parameters;
    private final BatchExecutionSource source;
    private final BooleanSupplier stopRequested;
    private final BatchJobStatistics statistics = new BatchJobStatistics();

    public DefaultBatchJobContext(final long executionId, final BatchJobParameters parameters,
            final BatchExecutionSource source, final BooleanSupplier stopRequested) {
        this.executionId = executionId;
        this.parameters = parameters;
        this.source = source;
        this.stopRequested = stopRequested;
    }

    @Override
    public long executionId() {
        return executionId;
    }

    @Override
    public BatchJobParameters parameters() {
        return parameters;
    }

    @Override
    public BatchExecutionSource source() {
        return source;
    }

    @Override
    public void addFetched(final long count) {
        statistics.addFetched(count);
    }

    @Override
    public void addProcessed(final long count) {
        statistics.addProcessed(count);
    }

    @Override
    public void addSkipped(final long count) {
        statistics.addSkipped(count);
    }

    @Override
    public void addFailed(final String reference, final String message) {
        statistics.addFailed(reference, message);
    }

    @Override
    public void addFailed(final long count) {
        statistics.addFailed(count);
    }

    @Override
    public boolean isStopRequested() {
        return stopRequested.getAsBoolean();
    }

    public BatchJobStatistics statistics() {
        return statistics;
    }
}
