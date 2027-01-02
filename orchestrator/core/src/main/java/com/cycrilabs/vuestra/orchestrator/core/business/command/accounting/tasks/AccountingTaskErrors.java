package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.ws.rs.BadRequestException;

import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Runs calls of the accounting services within a task and reports the expected exceptions, whose
 * messages are written for the user, with HTTP 400. Every other exception is passed on, so that it
 * is logged and its message does not reach the client.
 */
final class AccountingTaskErrors {
    private AccountingTaskErrors() {
    }

    /**
     * Checks within the validating task that an entity exists.
     *
     * @param entityName name of the entity for the message, e.g. "Category"
     * @param id ID of the entity
     * @param read reads the entity
     * @throws ProcessValidationError if the entity does not exist
     */
    static void requireExisting(final String entityName, final UUID id, final Call read) {
        try {
            read.run();
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(
                    MessageFormat.format("{0} with ID \"{1}\" not found.", entityName, id));
        }
    }

    /**
     * Runs a change within the executing task.
     *
     * @param failure what failed; the message of the exception is appended to it
     * @param change changes the entity
     * @throws ProcessValidationError if an entity does not exist
     * @throws BadRequestException if a rule is violated. The unchecked exception of the service has
     *         already marked the transaction for rollback, so the process cannot end with a
     *         validation error
     */
    static void reportExpected(final String failure, final Call change) {
        try {
            change.run();
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(failure + ": " + e.getMessage());
        } catch (final InvalidCategoryException | InvalidTransactionException e) {
            throw new BadRequestException(failure + ": " + e.getMessage(), e);
        }
    }

    @FunctionalInterface
    interface Call {
        void run() throws DataNotFoundException;
    }
}
