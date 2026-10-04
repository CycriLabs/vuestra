package com.cycrilabs.vuestra.accounting.api.shared.entity;

import java.util.Currency;

public class CurrencyMismatchException extends RuntimeException {
    public CurrencyMismatchException(final Currency expected, final Currency actual) {
        super("Currency mismatch: expected " + expected.getCurrencyCode() + " but got "
                + actual.getCurrencyCode());
    }
}
