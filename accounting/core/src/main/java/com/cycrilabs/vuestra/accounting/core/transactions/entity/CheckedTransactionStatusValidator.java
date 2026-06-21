package com.cycrilabs.vuestra.accounting.core.transactions.entity;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;

@FunctionalInterface
public interface CheckedTransactionStatusValidator {
    void accept(Transaction transaction) throws InvalidTransactionException;
}
