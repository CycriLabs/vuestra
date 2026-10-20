package com.cycrilabs.vuestra.accounting.api.investments.entity;

public enum SecurityPriceSyncStatus {
    RUNNING,
    /**
     * The prices of all selected securities were synchronized.
     */
    SUCCEEDED,
    /**
     * The prices of some securities were synchronized; the others failed or were not processed
     * because the run was stopped.
     */
    PARTIALLY_FAILED,
    /**
     * The price of no security was synchronized, e.g. because the provider could not be read.
     */
    FAILED
}
