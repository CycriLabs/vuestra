package com.cycrilabs.vuestra.accounting.api.dividends.entity;

public enum DividendSyncStatus {
    RUNNING,
    /**
     * Every selected security succeeded or was skipped because its dividends are recent.
     */
    SUCCEEDED,
    /**
     * Some securities were synchronized, others failed or were not processed because the run
     * was stopped.
     */
    PARTIALLY_FAILED,
    /**
     * No security was synchronized, although some failed or the run was stopped.
     */
    FAILED
}
