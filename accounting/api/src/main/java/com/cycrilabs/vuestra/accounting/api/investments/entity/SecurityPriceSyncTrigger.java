package com.cycrilabs.vuestra.accounting.api.investments.entity;

public enum SecurityPriceSyncTrigger {
    /**
     * Started by the schedule of the backend.
     */
    SCHEDULED,
    /**
     * Started through the API.
     */
    MANUAL
}
