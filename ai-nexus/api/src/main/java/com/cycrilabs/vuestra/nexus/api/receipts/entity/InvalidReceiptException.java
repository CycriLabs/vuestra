package com.cycrilabs.vuestra.nexus.api.receipts.entity;

/**
 * The file of a receipt cannot be parsed, e.g. because it is no readable image. The message
 * describes the problem of the file; failures of the AI provider are not reported with it.
 */
public class InvalidReceiptException extends RuntimeException {
    public InvalidReceiptException(final String message) {
        super(message);
    }

    public InvalidReceiptException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
