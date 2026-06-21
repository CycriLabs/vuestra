package com.cycrilabs.vuestra.accounting.api.transactions.entity;

public class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(final String message) {
        super(message);
    }
}
