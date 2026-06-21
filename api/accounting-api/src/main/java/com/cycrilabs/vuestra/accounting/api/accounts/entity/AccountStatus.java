package com.cycrilabs.vuestra.accounting.api.accounts.entity;

/**
 * Specifies all available states of an {@link AccountDTO}.
 */
public enum AccountStatus {
    /**
     * The account is active and can be used for transactions.
     */
    ACTIVE,
    /**
     * The account is inactive and cannot be used for transactions.
     */
    INACTIVE,
    /**
     * The account is closed and finalized.
     */
    CLOSED
}
