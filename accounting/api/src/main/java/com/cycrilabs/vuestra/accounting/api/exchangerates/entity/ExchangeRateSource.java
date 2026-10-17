package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

/**
 * Origin of an exchange rate. The synchronization never overwrites a {@link #MANUAL} rate.
 */
public enum ExchangeRateSource {
    /**
     * Set through the API, e.g. entered by a user; also a synchronized rate that was set again.
     */
    MANUAL,
    /**
     * Imported by the exchange-rate synchronization from the configured provider.
     */
    SYNCHRONIZED
}
