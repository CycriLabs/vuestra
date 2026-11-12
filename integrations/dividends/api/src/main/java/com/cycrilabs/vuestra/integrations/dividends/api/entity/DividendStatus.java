package com.cycrilabs.vuestra.integrations.dividends.api.entity;

/**
 * State of a dividend event at the provider.
 */
public enum DividendStatus {
    /**
     * Declared, but not paid yet: the payment date, or the ex date if the payment date is
     * unknown, lies in the future.
     */
    ANNOUNCED,
    /**
     * Paid; the payment date, or the ex date if the payment date is unknown, has passed.
     */
    PAID
}
