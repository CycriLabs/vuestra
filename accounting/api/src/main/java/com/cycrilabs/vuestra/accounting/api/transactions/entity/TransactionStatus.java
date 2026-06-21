package com.cycrilabs.vuestra.accounting.api.transactions.entity;

/**
 * Transaction status.
 */
public enum TransactionStatus {
    /**
     * In the Draft state, the transaction can be changed or deleted. The transaction doesn't affect
     * the account balance yet. The state can be changed to {@link TransactionStatus#FINAL}.
     */
    DRAFT,
    /**
     * Final state of a transaction. In this state, the transaction can't be changed or deleted.
     * The transaction is applied to the account and affects the account balance. The state itself
     * can't be changed anymore.
     */
    FINAL,
    /**
     * In the Discard state, transactions are not applied to the account and don't affect the
     * balance. The transaction can't be changed or deleted. The state itself can't be changed
     * anymore.
     */
    DISCARD,
}
