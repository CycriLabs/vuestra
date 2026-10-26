package com.cycrilabs.vuestra.accounting.api.earnings.entity;

/**
 * Exception thrown when a earnings synchronization is started while another one is running.
 */
public class EarningsSyncInProgressException extends RuntimeException {
    public EarningsSyncInProgressException() {
        super("A earnings synchronization is already running");
    }
}
