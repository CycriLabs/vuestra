package com.cycrilabs.vuestra.accounting.api.earnings.entity;

public enum EarningsSyncTrigger {
    /**
     * Started by the schedule of the backend.
     */
    SCHEDULED,
    /**
     * Started through the API.
     */
    MANUAL
}
