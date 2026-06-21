package com.cycrilabs.vuestra.accounting.api.transactions.entity;

/**
 * Transaction type.
 */
public enum TransactionType {
    PAYMENT,
    PURCHASE,
    /**
     * Transfer transaction. Money is moved from one account to another.
     */
    TRANSFER,
}
