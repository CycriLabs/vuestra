package com.cycrilabs.vuestra.accounting.api.dividends.entity;

public enum DividendSyncTrigger {
    /**
     * Started by the schedule of the backend.
     */
    SCHEDULED,
    /**
     * Started through the API.
     */
    MANUAL
}
