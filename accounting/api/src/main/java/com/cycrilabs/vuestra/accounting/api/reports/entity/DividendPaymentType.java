package com.cycrilabs.vuestra.accounting.api.reports.entity;

public enum DividendPaymentType {
    /**
     * Booked dividend trade.
     */
    RECEIVED,
    /**
     * Expected payment of a dividend the company declared.
     */
    ANNOUNCED,
    /**
     * Expected payment estimated from the dividends of the last twelve months.
     */
    ESTIMATED
}
