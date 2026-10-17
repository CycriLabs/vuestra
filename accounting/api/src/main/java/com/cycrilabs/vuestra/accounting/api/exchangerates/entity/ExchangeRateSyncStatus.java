package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

public enum ExchangeRateSyncStatus {
    RUNNING,
    /**
     * All retrieved rates were created, updated or skipped.
     */
    SUCCEEDED,
    /**
     * Some retrieved rates were invalid or could not be saved; the others were processed.
     */
    COMPLETED_WITH_ERRORS,
    /**
     * The provider could not be read or none of the retrieved rates could be processed.
     */
    FAILED
}
