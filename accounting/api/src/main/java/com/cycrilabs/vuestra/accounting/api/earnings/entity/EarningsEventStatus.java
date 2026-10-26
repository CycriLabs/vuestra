package com.cycrilabs.vuestra.accounting.api.earnings.entity;

/**
 * State of an earnings announcement.
 */
public enum EarningsEventStatus {
    /**
     * Announced for a day in the future; only estimates are known.
     */
    UPCOMING,
    /**
     * Published: the reported earnings are known or the announcement date has passed.
     */
    REPORTED
}
