package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.util.UUID;

/**
 * Exception thrown when an invalid status transition is attempted.
 */
public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(final UUID id, final TransactionStatus current,
            final TransactionStatus next) {
        super("Invalid status transition for transaction " + id + ": " + current + " -> " + next);
    }
}
