package com.cycrilabs.vuestra.accounting.api.exchangerates.entity;

/**
 * Exception thrown when a synchronization is started while another one is running.
 */
public class ExchangeRateSyncInProgressException extends RuntimeException {
    public ExchangeRateSyncInProgressException() {
        super("An exchange-rate synchronization is already running");
    }
}
