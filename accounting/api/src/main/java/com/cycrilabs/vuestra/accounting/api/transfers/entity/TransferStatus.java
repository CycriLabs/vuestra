package com.cycrilabs.vuestra.accounting.api.transfers.entity;

/**
 * Specifies all available states of a {@link TransferDTO}.
 */
public enum TransferStatus {
    /**
     * The transfer was suggested by the matching of transactions and awaits confirmation.
     */
    PENDING,
    /**
     * The transfer was created or confirmed by a user.
     */
    CONFIRMED
}
