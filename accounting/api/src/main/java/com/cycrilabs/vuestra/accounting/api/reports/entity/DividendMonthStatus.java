package com.cycrilabs.vuestra.accounting.api.reports.entity;

public enum DividendMonthStatus {
    /**
     * No data for the month, e.g. before the first holding or dividend of any investment account;
     * the amounts are {@code null}, not zero.
     */
    UNAVAILABLE,
    /**
     * Past month: the dividends received; zero if nothing was paid.
     */
    RECEIVED,
    /**
     * Current month: the dividends received so far plus the forecast of the rest.
     */
    PARTIAL,
    /**
     * Future month: the forecast.
     */
    FORECAST
}
