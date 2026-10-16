package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

public enum ExchangeRateSyncTrigger {
    /**
     * Started by the schedule of the backend.
     */
    SCHEDULED,
    /**
     * Started through the API.
     */
    MANUAL
}
