package com.cycrilabs.vuestra.accounting.api.dividends.entity;

/**
 * Exception thrown when a dividend synchronization is started while another one is running.
 */
public class DividendSyncInProgressException extends RuntimeException {
    public DividendSyncInProgressException() {
        super("A dividend synchronization is already running");
    }
}
