package com.cycrilabs.vuestra.accounting.api.transfers.entity;

/**
 * Exception thrown when a transfer operation violates a domain rule.
 */
public class InvalidTransferException extends RuntimeException {
    public InvalidTransferException(final String message) {
        super(message);
    }
}
