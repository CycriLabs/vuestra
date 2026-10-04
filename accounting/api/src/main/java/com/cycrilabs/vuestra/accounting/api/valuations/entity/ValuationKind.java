package com.cycrilabs.vuestra.accounting.api.valuations.entity;

/**
 * Specifies why the balance of an account was set to an absolute value.
 */
public enum ValuationKind {
    /**
     * Balance of the account before its first transaction.
     */
    OPENING_ANCHOR,
    /**
     * Current value of an account whose balance is not driven by transactions, e.g. a property.
     */
    CURRENT_ANCHOR,
    /**
     * Balance confirmed by the user, e.g. from a bank statement.
     */
    RECONCILIATION
}
