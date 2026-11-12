package com.cycrilabs.vuestra.orchestrator.core.business.command.batches.tasks;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Runs a call of the batch management within a task. In the validating task, its exceptions
 * become a {@link ProcessValidationError}. In the executing task, which has no error boundary
 * event, they are passed on to be answered by the resource: they arise there only if something
 * changed between both tasks, e.g. a parallel start of the same job.
 */
public final class BatchTaskErrors {
    private BatchTaskErrors() {
    }

    public static <T> T reportAsValidationError(final boolean validateOnly, final Call<T> call)
            throws DataNotFoundException {
        try {
            return call.run();
        } catch (final InvalidBatchRequestException e) {
            if (!validateOnly) {
                throw e;
            }
            throw new ProcessValidationError(e.getDetails());
        } catch (final DataNotFoundException e) {
            if (!validateOnly) {
                throw e;
            }
            throw new ProcessValidationError(e.getMessage());
        }
    }

    @FunctionalInterface
    public interface Call<T> {
        T run() throws DataNotFoundException;
    }
}
